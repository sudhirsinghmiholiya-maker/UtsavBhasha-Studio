package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiDesignerService
import com.example.data.StudioPreferencesRepository
import com.example.model.AiDesignBlueprint
import com.example.model.AiDesignerChatMessage
import com.example.model.AiDesignerQuotaPolicy
import com.example.model.BrandKitProfile
import com.example.model.CustomPrintDimensions
import com.example.model.DesignFormatGroup
import com.example.model.DesignSizeUnit
import com.example.model.FlexSizePreset
import com.example.model.FlexSizePresets
import com.example.model.PosterDraft
import com.example.model.StudioLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AiDesignerVM"

sealed interface AiDesignerGenState {
    data object Idle : AiDesignerGenState
    data class Loading(val statusText: String) : AiDesignerGenState
    data class Success(val note: String) : AiDesignerGenState
    data class Error(val message: String) : AiDesignerGenState
    data object QuotaExceeded : AiDesignerGenState
}

data class AiDesignerState(
    val selectedGroup: DesignFormatGroup = DesignFormatGroup.FLEX_BANNER,
    val selectedPresetId: String? = "flex_8x4",
    val widthInput: String = "8",
    val heightInput: String = "4",
    val selectedUnit: DesignSizeUnit = DesignSizeUnit.FEET,
    val promptInput: String = "",
    val refinementInput: String = "",
    val genState: AiDesignerGenState = AiDesignerGenState.Idle,
    val currentBlueprint: AiDesignBlueprint? = null,
    val currentDraft: PosterDraft? = null,
    val chatHistory: List<AiDesignerChatMessage> = emptyList(),
    val sizeValidationError: String? = null
) {
    fun currentDimensions(): CustomPrintDimensions {
        val w = widthInput.trim().toFloatOrNull() ?: 0f
        val h = heightInput.trim().toFloatOrNull() ?: 0f
        return CustomPrintDimensions(w, h, selectedUnit)
    }
}

class AiDesignerViewModel(
    private val prefsRepo: StudioPreferencesRepository,
    private val aiService: AiDesignerService = AiDesignerService()
) : ViewModel() {

    private val _state = MutableStateFlow(AiDesignerState())
    val state: StateFlow<AiDesignerState> = _state.asStateFlow()

    fun selectGroup(group: DesignFormatGroup) {
        val firstPreset = FlexSizePresets.byGroup(group).firstOrNull()
        _state.update { current ->
            if (firstPreset != null) {
                current.copy(
                    selectedGroup = group,
                    selectedPresetId = firstPreset.id,
                    widthInput = formatInputNumber(firstPreset.width),
                    heightInput = formatInputNumber(firstPreset.height),
                    selectedUnit = firstPreset.unit,
                    sizeValidationError = null
                )
            } else {
                current.copy(selectedGroup = group)
            }
        }
    }

    fun selectPreset(preset: FlexSizePreset) {
        _state.update { current ->
            val updatedDraft = current.currentDraft?.let { draft ->
                val (pxW, pxH) = preset.toDimensions().toSafeRenderPixels()
                draft.copy(customWidthPx = pxW, customHeightPx = pxH)
            }
            current.copy(
                selectedGroup = preset.group,
                selectedPresetId = preset.id,
                widthInput = formatInputNumber(preset.width),
                heightInput = formatInputNumber(preset.height),
                selectedUnit = preset.unit,
                currentDraft = updatedDraft,
                sizeValidationError = null
            )
        }
    }

    fun updateWidthInput(raw: String) {
        val filtered = raw.filter { it.isDigit() || it == '.' }.take(6)
        _state.update { current ->
            val next = current.copy(widthInput = filtered, selectedPresetId = null, sizeValidationError = null)
            applyLiveDimensionsToDraft(next)
        }
    }

    fun updateHeightInput(raw: String) {
        val filtered = raw.filter { it.isDigit() || it == '.' }.take(6)
        _state.update { current ->
            val next = current.copy(heightInput = filtered, selectedPresetId = null, sizeValidationError = null)
            applyLiveDimensionsToDraft(next)
        }
    }

    fun selectUnit(unit: DesignSizeUnit) {
        _state.update { current ->
            val defaultW = when (unit) {
                DesignSizeUnit.FEET -> "8"
                DesignSizeUnit.INCHES -> "5"
                DesignSizeUnit.PIXELS -> "1080"
            }
            val defaultH = when (unit) {
                DesignSizeUnit.FEET -> "4"
                DesignSizeUnit.INCHES -> "7"
                DesignSizeUnit.PIXELS -> "1080"
            }
            val next = current.copy(
                selectedUnit = unit,
                selectedPresetId = null,
                widthInput = defaultW,
                heightInput = defaultH,
                sizeValidationError = null
            )
            applyLiveDimensionsToDraft(next)
        }
    }

    fun updatePromptInput(value: String) {
        _state.update { it.copy(promptInput = value.take(600)) }
    }

    fun updateRefinementInput(value: String) {
        _state.update { it.copy(refinementInput = value.take(400)) }
    }

    fun applyQuickPrompt(prompt: String, presetId: String? = null) {
        val preset = presetId?.let { id -> FlexSizePresets.all.firstOrNull { it.id == id } }
        if (preset != null) selectPreset(preset)
        _state.update { it.copy(promptInput = prompt) }
    }

    fun clearError() {
        _state.update { current ->
            if (current.genState is AiDesignerGenState.Error) {
                current.copy(genState = AiDesignerGenState.Idle)
            } else {
                current
            }
        }
    }

    fun clearQuotaExceeded() {
        _state.update { current ->
            if (current.genState is AiDesignerGenState.QuotaExceeded) {
                current.copy(genState = AiDesignerGenState.Idle)
            } else {
                current
            }
        }
    }

    fun generateNewDesign(
        targetLanguage: StudioLanguage,
        brandKit: BrandKitProfile,
        isPaidPlan: Boolean,
        savedQuotaDate: String,
        savedQuotaUsed: Int,
        quotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
        usageSnapshot: com.example.model.AiDailyUsageSnapshot? = null,
        isVerifiedAdmin: Boolean = false,
        onRecordUsage: (isPaid: Boolean) -> Unit = {}
    ) {
        val prompt = _state.value.promptInput.trim()
        if (prompt.isBlank()) {
            _state.update {
                it.copy(genState = AiDesignerGenState.Error("कृपया लिखें या बोलें कि आपको कौन-सा बैनर, ऐड या कार्ड बनवाना है।"))
            }
            return
        }
        runGeneration(
            userPrompt = prompt,
            targetLanguage = targetLanguage,
            brandKit = brandKit,
            isPaidPlan = isPaidPlan,
            savedQuotaDate = savedQuotaDate,
            savedQuotaUsed = savedQuotaUsed,
            isRefinement = false,
            quotaConfig = quotaConfig,
            usageSnapshot = usageSnapshot,
            isVerifiedAdmin = isVerifiedAdmin,
            onRecordUsage = onRecordUsage
        )
    }

    fun refineCurrentDesign(
        targetLanguage: StudioLanguage,
        brandKit: BrandKitProfile,
        isPaidPlan: Boolean,
        savedQuotaDate: String,
        savedQuotaUsed: Int,
        quotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
        usageSnapshot: com.example.model.AiDailyUsageSnapshot? = null,
        isVerifiedAdmin: Boolean = false,
        onRecordUsage: (isPaid: Boolean) -> Unit = {}
    ) {
        val instruction = _state.value.refinementInput.trim()
        if (instruction.isBlank() || _state.value.currentBlueprint == null) return
        runGeneration(
            userPrompt = instruction,
            targetLanguage = targetLanguage,
            brandKit = brandKit,
            isPaidPlan = isPaidPlan,
            savedQuotaDate = savedQuotaDate,
            savedQuotaUsed = savedQuotaUsed,
            isRefinement = true,
            quotaConfig = quotaConfig,
            usageSnapshot = usageSnapshot,
            isVerifiedAdmin = isVerifiedAdmin,
            onRecordUsage = onRecordUsage
        )
    }

    private fun runGeneration(
        userPrompt: String,
        targetLanguage: StudioLanguage,
        brandKit: BrandKitProfile,
        isPaidPlan: Boolean,
        savedQuotaDate: String,
        savedQuotaUsed: Int,
        isRefinement: Boolean,
        quotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
        usageSnapshot: com.example.model.AiDailyUsageSnapshot? = null,
        isVerifiedAdmin: Boolean = false,
        onRecordUsage: (isPaid: Boolean) -> Unit = {}
    ) {
        val currentState = _state.value
        val dims = currentState.currentDimensions()
        if (!dims.isValid()) {
            val rangeMsg = when (dims.unit) {
                DesignSizeUnit.FEET -> "चौड़ाई/ऊँचाई 0.5 से 100 ft के बीच रखें।"
                DesignSizeUnit.INCHES -> "चौड़ाई/ऊँचाई 1 से 600 in के बीच रखें।"
                DesignSizeUnit.PIXELS -> "चौड़ाई/ऊँचाई 200 से 12000 px के बीच रखें।"
            }
            _state.update { it.copy(sizeValidationError = rangeMsg) }
            return
        }

        val todayKey = AiDesignerQuotaPolicy.todayKey()
        val effectiveUsage = usageSnapshot ?: com.example.model.AiDailyUsageSnapshot(
            dateKey = todayKey,
            freeTextUsed = AiDesignerQuotaPolicy.usedTodayCount(savedQuotaDate, savedQuotaUsed, todayKey)
        )
        when (
            val decision = com.example.model.AiQuotaDecisionEngine.checkTextUsage(
                isPaidOrOperator = isPaidPlan,
                isVerifiedAdmin = isVerifiedAdmin,
                config = quotaConfig,
                usage = effectiveUsage
            )
        ) {
            is com.example.model.AiUsageCheckResult.NeedsRewardedAdOrUpgrade -> {
                _state.update { it.copy(genState = AiDesignerGenState.QuotaExceeded) }
                return
            }
            is com.example.model.AiUsageCheckResult.FairUseCapReached -> {
                _state.update {
                    it.copy(
                        genState = AiDesignerGenState.Error(
                            "आज की सुरक्षित Fair-Use सीमा (${decision.cap} डिज़ाइन) पूरी हुई। कल सुबह सीमा अपने आप रीसेट होगी — तब तक ऑफ़लाइन 83+ टेम्पलेट्स इस्तेमाल करें।"
                        )
                    )
                }
                return
            }
            else -> Unit
        }

        val previousBlueprint = if (isRefinement) currentState.currentBlueprint else null
        val userMsg = AiDesignerChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = userPrompt,
            sizeBadge = dims.formattedSize()
        )

        _state.update {
            it.copy(
                sizeValidationError = null,
                genState = AiDesignerGenState.Loading(
                    if (isRefinement) "डिज़ाइन में बदलाव हो रहा है..." else "AI आपका डिज़ाइन व मैटर तैयार कर रहा है..."
                ),
                chatHistory = (it.chatHistory + userMsg).takeLast(12),
                refinementInput = if (isRefinement) "" else it.refinementInput
            )
        }

        viewModelScope.launch {
            try {
                // Free users strictly route to fast/economy gemini-3.5-flash-lite;
                // Paid/Operator/Admin users route to gemini-4-hydrogen with automatic failover.
                val blueprint = aiService.generateDesignBlueprint(
                    userRequest = userPrompt,
                    targetLanguage = targetLanguage,
                    requestedDimensions = dims,
                    brandKit = brandKit,
                    previousBlueprint = previousBlueprint,
                    preferEconomyModel = !isPaidPlan && !isVerifiedAdmin
                )

                val draft = blueprint.toPosterDraft(
                    brandKit = brandKit,
                    showWatermark = !isPaidPlan && !isVerifiedAdmin,
                    dimensionsOverride = dims
                )

                // Record quota usage ONLY after a successful AI response
                if (!isPaidPlan && !isVerifiedAdmin && usageSnapshot == null) {
                    prefsRepo.consumeFreeAiDesignCredit(todayKey)
                }
                onRecordUsage(isPaidPlan)

                val note = blueprint.assistantNote.ifBlank {
                    "${dims.formattedSize()} डिज़ाइन तैयार है — अब Studio में खोलें या और बदलाव लिखें।"
                }
                val aiMsg = AiDesignerChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = note,
                    sizeBadge = dims.displayBadge()
                )
                _state.update {
                    it.copy(
                        currentBlueprint = blueprint,
                        currentDraft = draft,
                        genState = AiDesignerGenState.Success(note),
                        chatHistory = (it.chatHistory + aiMsg).takeLast(12)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Designer request timed out", e)
                _state.update {
                    it.copy(
                        genState = AiDesignerGenState.Error("AI समय पर जवाब नहीं दे पाया। कृपया फिर से प्रयास करें।")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Designer generation failed", e)
                val friendly = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "AI डिज़ाइन तैयार नहीं हो सका। इंटरनेट या App Check जाँचें।"
                _state.update { it.copy(genState = AiDesignerGenState.Error(friendly)) }
            }
        }
    }

    private fun applyLiveDimensionsToDraft(state: AiDesignerState): AiDesignerState {
        val draft = state.currentDraft ?: return state
        val dims = state.currentDimensions()
        if (!dims.isValid()) return state
        val (pxW, pxH) = dims.toSafeRenderPixels()
        return state.copy(currentDraft = draft.copy(customWidthPx = pxW, customHeightPx = pxH))
    }

    private fun formatInputNumber(v: Float): String {
        val r = v.toInt()
        return if (kotlin.math.abs(v - r) < 0.01f) r.toString() else v.toString()
    }
}
