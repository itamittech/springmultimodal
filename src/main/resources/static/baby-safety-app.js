// =====================================================
// GLOBAL STATE
// =====================================================
let portionImageFile = null;
let chokingImageFile = null;
let coachAudioFile = null;
let coachMediaRecorder = null;
let coachRecordingTimer = null;
let coachRecordedChunks = [];
let groceryImageFile = null;

// =====================================================
// TAB SWITCHING
// =====================================================
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        const tab = btn.dataset.tab;

        // Update buttons
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');

        // Update content
        document.querySelectorAll('.tab-content').forEach(content => {
            content.classList.remove('active');
        });
        document.getElementById(`${tab}Tab`).classList.add('active');
    });
});

// =====================================================
// FEATURE 1: PORTION ANALYZER
// =====================================================

// Drop zone setup
const portionDropZone = document.getElementById('portionDropZone');
const portionImageInput = document.getElementById('portionImageInput');
const portionPreview = document.getElementById('portionPreview');
const portionPreviewImage = document.getElementById('portionPreviewImage');
const analyzePortionBtn = document.getElementById('analyzePortionBtn');
const portionAge = document.getElementById('portionAge');

portionDropZone.addEventListener('click', () => portionImageInput.click());
portionDropZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    portionDropZone.classList.add('drag-over');
});
portionDropZone.addEventListener('dragleave', () => {
    portionDropZone.classList.remove('drag-over');
});
portionDropZone.addEventListener('drop', (e) => {
    e.preventDefault();
    portionDropZone.classList.remove('drag-over');
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('image/')) {
        handlePortionImage(file);
    }
});

portionImageInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) handlePortionImage(file);
});

portionAge.addEventListener('input', validatePortionForm);

function handlePortionImage(file) {
    portionImageFile = file;
    const reader = new FileReader();
    reader.onload = (e) => {
        portionPreviewImage.src = e.target.result;
        portionDropZone.style.display = 'none';
        portionPreview.style.display = 'block';
        validatePortionForm();
    };
    reader.readAsDataURL(file);
}

function removePortionImage() {
    portionImageFile = null;
    portionImageInput.value = '';
    portionDropZone.style.display = 'flex';
    portionPreview.style.display = 'none';
    validatePortionForm();
}

function validatePortionForm() {
    const isValid = portionImageFile && portionAge.value && portionAge.value >= 4;
    analyzePortionBtn.disabled = !isValid;
}

analyzePortionBtn.addEventListener('click', analyzePortion);

async function analyzePortion() {
    const formData = new FormData();
    formData.append('meal', portionImageFile);
    formData.append('age', portionAge.value);
    formData.append('language', document.getElementById('portionLanguage').value);
    formData.append('includeAudio', 'true'); // Enable audio response

    document.getElementById('portionLoading').style.display = 'block';
    document.querySelector('#portionTab .input-section').style.display = 'none';

    try {
        const response = await fetch('/api/baby-safety/analyze-portion', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Analysis failed');

        const data = await response.json();
        displayPortionResults(data);
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to analyze portion. Please try again.');
        resetPortion();
    } finally {
        document.getElementById('portionLoading').style.display = 'none';
    }
}

function displayPortionResults(data) {
    // Status
    const statusIcons = { perfect: '✅', too_much: '⚠️', too_little: '📏' };
    const statusTexts = {
        perfect: 'Perfect Portion Size!',
        too_much: 'Portion Might Be Too Large',
        too_little: 'Portion Might Be Too Small'
    };

    document.getElementById('portionStatusIcon').textContent = statusIcons[data.portion_assessment] || '📊';
    document.getElementById('portionStatusText').textContent = statusTexts[data.portion_assessment] || 'Portion Analysis';

    // Meal overview
    document.getElementById('mealDescription').textContent = data.meal_description;
    const foodTags = data.identified_foods.map(food =>
        `<span class="food-tag">${food}</span>`
    ).join('');
    document.getElementById('identifiedFoods').innerHTML = foodTags;

    // Portion assessment
    document.getElementById('estimatedPortion').textContent = data.estimated_portion;
    document.getElementById('recommendedPortion').textContent = data.recommended_portion;
    document.getElementById('portionFeedback').textContent = data.portion_feedback;

    // Nutrition
    document.getElementById('nutritionFeedback').textContent = data.nutrition_feedback;

    // Suggestions
    const suggestionsList = data.suggestions.map(s => `<li>${s}</li>`).join('');
    document.getElementById('portionSuggestions').innerHTML = suggestionsList;

    // Tips
    const tipsList = data.parent_tips.map(t => `<li>${t}</li>`).join('');
    document.getElementById('portionTips').innerHTML = tipsList;

    const resultsContainer = document.getElementById('portionResults');
    resultsContainer.style.display = 'block';

    // Play audio response if available
    playResponseAudio(data, resultsContainer);
}

function resetPortion() {
    removePortionImage();
    portionAge.value = '';
    document.querySelector('#portionTab .input-section').style.display = 'block';
    document.getElementById('portionResults').style.display = 'none';
    document.getElementById('portionLoading').style.display = 'none';
}

// =====================================================
// FEATURE 2: CHOKING HAZARD DETECTOR
// =====================================================

const chokingDropZone = document.getElementById('chokingDropZone');
const chokingImageInput = document.getElementById('chokingImageInput');
const chokingPreview = document.getElementById('chokingPreview');
const chokingPreviewImage = document.getElementById('chokingPreviewImage');
const checkChokingBtn = document.getElementById('checkChokingBtn');
const chokingAge = document.getElementById('chokingAge');

chokingDropZone.addEventListener('click', () => chokingImageInput.click());
chokingDropZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    chokingDropZone.classList.add('drag-over');
});
chokingDropZone.addEventListener('dragleave', () => {
    chokingDropZone.classList.remove('drag-over');
});
chokingDropZone.addEventListener('drop', (e) => {
    e.preventDefault();
    chokingDropZone.classList.remove('drag-over');
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('image/')) {
        handleChokingImage(file);
    }
});

chokingImageInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) handleChokingImage(file);
});

chokingAge.addEventListener('input', validateChokingForm);

function handleChokingImage(file) {
    chokingImageFile = file;
    const reader = new FileReader();
    reader.onload = (e) => {
        chokingPreviewImage.src = e.target.result;
        chokingDropZone.style.display = 'none';
        chokingPreview.style.display = 'block';
        validateChokingForm();
    };
    reader.readAsDataURL(file);
}

function removeChokingImage() {
    chokingImageFile = null;
    chokingImageInput.value = '';
    chokingDropZone.style.display = 'flex';
    chokingPreview.style.display = 'none';
    validateChokingForm();
}

function validateChokingForm() {
    const isValid = chokingImageFile && chokingAge.value && chokingAge.value >= 4;
    checkChokingBtn.disabled = !isValid;
}

checkChokingBtn.addEventListener('click', checkChokingHazards);

async function checkChokingHazards() {
    const formData = new FormData();
    formData.append('food', chokingImageFile);
    formData.append('age', chokingAge.value);
    formData.append('language', document.getElementById('chokingLanguage').value);
    formData.append('includeAudio', 'true'); // Enable audio response

    document.getElementById('chokingLoading').style.display = 'block';
    document.querySelector('#chokingTab .input-section').style.display = 'none';

    try {
        const response = await fetch('/api/baby-safety/check-choking-hazards', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Analysis failed');

        const data = await response.json();
        displayChokingResults(data);
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to analyze choking hazards. Please try again.');
        resetChoking();
    } finally {
        document.getElementById('chokingLoading').style.display = 'none';
    }
}

function displayChokingResults(data) {
    // Status
    const statusIcons = { safe: '✅', caution: '⚠️', unsafe: '🚨' };
    const statusTexts = {
        safe: 'All Clear - Food is Safe!',
        caution: 'Some Concerns - Check Below',
        unsafe: 'Safety Issues Detected'
    };

    document.getElementById('chokingStatusIcon').textContent = statusIcons[data.safety_level] || '🔍';
    document.getElementById('chokingStatusText').textContent = statusTexts[data.safety_level] || 'Safety Analysis';

    // Overall assessment
    document.getElementById('overallAssessment').innerHTML = `<p>${data.overall_assessment}</p>`;

    // Choking hazards
    if (data.choking_hazards && data.choking_hazards.length > 0) {
        const hazardsHtml = data.choking_hazards.map(hazard => `
            <div class="hazard-item ${hazard.risk_level}-risk">
                <div class="hazard-header">
                    <span class="hazard-food">${hazard.food_item}</span>
                    <span class="risk-badge ${hazard.risk_level}">${hazard.risk_level.toUpperCase()} RISK</span>
                </div>
                <p class="hazard-description">${hazard.description}</p>
                <div class="hazard-fix">
                    <strong>How to fix:</strong> ${hazard.how_to_fix}
                </div>
            </div>
        `).join('');
        document.getElementById('hazardsList').innerHTML = hazardsHtml;
        document.getElementById('hazardsSection').style.display = 'block';
    } else {
        document.getElementById('hazardsSection').style.display = 'none';
    }

    // Required actions
    if (data.required_actions && data.required_actions.length > 0) {
        const actionsHtml = data.required_actions.map(action => `<li>${action}</li>`).join('');
        document.getElementById('requiredActions').innerHTML = actionsHtml;
        document.getElementById('actionsSection').style.display = 'block';
    } else {
        document.getElementById('actionsSection').style.display = 'none';
    }

    // Safe items
    if (data.safe_items && data.safe_items.length > 0) {
        const safeHtml = data.safe_items.map(item => `<span class="food-tag safe">${item}</span>`).join('');
        document.getElementById('safeItems').innerHTML = safeHtml;
        document.getElementById('safeItemsSection').style.display = 'block';
    } else {
        document.getElementById('safeItemsSection').style.display = 'none';
    }

    // Preparation tips
    if (data.preparation_tips && data.preparation_tips.length > 0) {
        const tipsHtml = data.preparation_tips.map(tip => `<li>${tip}</li>`).join('');
        document.getElementById('preparationTips').innerHTML = tipsHtml;
        document.getElementById('prepTipsSection').style.display = 'block';
    } else {
        document.getElementById('prepTipsSection').style.display = 'none';
    }

    // Identified foods
    if (data.identified_foods && data.identified_foods.length > 0) {
        const foodsHtml = data.identified_foods.map(food => `
            <div class="identified-food-item ${food.safety_status}">
                <span class="food-name">${food.name}</span>
                <span class="food-status">${food.safety_status}</span>
                <p class="food-reason">${food.reason}</p>
            </div>
        `).join('');
        document.getElementById('chokingFoodsList').innerHTML = foodsHtml;
    }

    const resultsContainer = document.getElementById('chokingResults');
    resultsContainer.style.display = 'block';

    // Play audio response if available
    playResponseAudio(data, resultsContainer);
}

function resetChoking() {
    removeChokingImage();
    chokingAge.value = '';
    document.querySelector('#chokingTab .input-section').style.display = 'block';
    document.getElementById('chokingResults').style.display = 'none';
    document.getElementById('chokingLoading').style.display = 'none';
}

// =====================================================
// FEATURE 3: GRANDPARENT SAFETY COACH
// =====================================================

// Method tabs (text vs voice)
document.querySelectorAll('.method-tab').forEach(tab => {
    tab.addEventListener('click', () => {
        const method = tab.dataset.method;

        document.querySelectorAll('.method-tab').forEach(t => t.classList.remove('active'));
        tab.classList.add('active');

        document.querySelectorAll('.method-content').forEach(content => {
            content.classList.remove('active');
        });
        document.getElementById(`${method}Method`).classList.add('active');
    });
});

// Text method
const safetyQuestion = document.getElementById('safetyQuestion');
const askQuestionBtn = document.getElementById('askQuestionBtn');
const coachAge = document.getElementById('coachAge');

safetyQuestion.addEventListener('input', () => {
    askQuestionBtn.disabled = !safetyQuestion.value.trim();
});

askQuestionBtn.addEventListener('click', askSafetyQuestion);

function fillQuestion(question) {
    safetyQuestion.value = question;
    askQuestionBtn.disabled = false;
}

async function askSafetyQuestion() {
    const question = safetyQuestion.value.trim();
    const age = coachAge.value || null;
    const language = document.getElementById('coachLanguage').value;

    const formData = new FormData();
    formData.append('question', question);
    if (age) formData.append('age', age);
    formData.append('language', language);
    formData.append('includeAudio', 'true'); // Enable audio response

    document.getElementById('coachLoading').style.display = 'block';
    document.querySelector('#coachTab .input-section').style.display = 'none';

    try {
        const response = await fetch('/api/baby-safety/ask-safety-question', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Request failed');

        const data = await response.json();
        displayCoachResults(data);
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to get safety guidance. Please try again.');
        resetCoach();
    } finally {
        document.getElementById('coachLoading').style.display = 'none';
    }
}

// Voice method
const coachRecordBtn = document.getElementById('coachRecordBtn');
const coachRecordingStatus = document.getElementById('coachRecordingStatus');
const coachRecordingTime = document.getElementById('coachRecordingTime');
const coachAudioInput = document.getElementById('coachAudioInput');
const coachAudioPreview = document.getElementById('coachAudioPreview');
const coachAudioPlayer = document.getElementById('coachAudioPlayer');
const askVoiceQuestionBtn = document.getElementById('askVoiceQuestionBtn');

coachRecordBtn.addEventListener('click', toggleCoachRecording);
coachAudioInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) handleCoachAudio(file);
});
askVoiceQuestionBtn.addEventListener('click', askSafetyQuestionVoice);

async function toggleCoachRecording() {
    if (coachMediaRecorder && coachMediaRecorder.state === 'recording') {
        stopCoachRecording();
    } else {
        await startCoachRecording();
    }
}

async function startCoachRecording() {
    try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
        coachMediaRecorder = new MediaRecorder(stream);
        coachRecordedChunks = [];

        coachMediaRecorder.ondataavailable = (e) => {
            if (e.data.size > 0) coachRecordedChunks.push(e.data);
        };

        coachMediaRecorder.onstop = () => {
            const blob = new Blob(coachRecordedChunks, { type: 'audio/webm' });
            const file = new File([blob], 'recording.webm', { type: 'audio/webm' });
            handleCoachAudio(file);
            stream.getTracks().forEach(track => track.stop());
        };

        coachMediaRecorder.start();
        coachRecordBtn.innerHTML = '<span class="record-icon stop">⏹</span> Stop Recording';
        coachRecordBtn.classList.add('recording');
        coachRecordingStatus.style.display = 'flex';

        let seconds = 0;
        coachRecordingTimer = setInterval(() => {
            seconds++;
            const mins = Math.floor(seconds / 60);
            const secs = seconds % 60;
            coachRecordingTime.textContent = `${mins}:${secs.toString().padStart(2, '0')}`;
        }, 1000);
    } catch (error) {
        console.error('Error accessing microphone:', error);
        alert('Could not access microphone. Please check permissions.');
    }
}

function stopCoachRecording() {
    if (coachMediaRecorder && coachMediaRecorder.state === 'recording') {
        coachMediaRecorder.stop();
        coachRecordBtn.innerHTML = '<span class="record-icon">⏺</span> Start Recording';
        coachRecordBtn.classList.remove('recording');
        coachRecordingStatus.style.display = 'none';
        clearInterval(coachRecordingTimer);
        coachRecordingTime.textContent = '0:00';
    }
}

function handleCoachAudio(file) {
    coachAudioFile = file;
    const url = URL.createObjectURL(file);
    coachAudioPlayer.src = url;
    coachAudioPreview.style.display = 'block';
    askVoiceQuestionBtn.disabled = false;
}

function removeCoachAudio() {
    coachAudioFile = null;
    coachAudioInput.value = '';
    coachAudioPreview.style.display = 'none';
    askVoiceQuestionBtn.disabled = true;
}

async function askSafetyQuestionVoice() {
    const age = coachAge.value || null;
    const language = document.getElementById('coachLanguage').value;

    const formData = new FormData();
    formData.append('audio', coachAudioFile);
    if (age) formData.append('age', age);
    formData.append('language', language);
    formData.append('includeAudio', 'true'); // Enable audio response

    document.getElementById('coachLoading').style.display = 'block';
    document.querySelector('#coachTab .input-section').style.display = 'none';

    try {
        const response = await fetch('/api/baby-safety/ask-safety-question-voice', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Request failed');

        const data = await response.json();
        displayCoachResults(data);
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to get safety guidance. Please try again.');
        resetCoach();
    } finally {
        document.getElementById('coachLoading').style.display = 'none';
    }
}

function displayCoachResults(data) {
    // Status
    const statusIcons = { safe: '✅', caution: '⚠️', unsafe: '🚫' };
    document.getElementById('coachStatusIcon').textContent = statusIcons[data.safety_level] || '💬';
    document.getElementById('coachShortAnswer').textContent = data.short_answer;

    // Question
    document.getElementById('coachQuestion').textContent = data.question;

    // Explanation
    document.getElementById('detailedExplanation').textContent = data.detailed_explanation;

    // Why it matters
    document.getElementById('whyItMatters').textContent = data.why_it_matters;
    document.getElementById('scientificBasis').textContent = data.scientific_basis;

    // Recommendations
    if (data.recommendations && data.recommendations.length > 0) {
        const recsHtml = data.recommendations.map(rec => `<li>${rec}</li>`).join('');
        document.getElementById('recommendations').innerHTML = recsHtml;
        document.getElementById('recommendationsSection').style.display = 'block';
    } else {
        document.getElementById('recommendationsSection').style.display = 'none';
    }

    // Alternatives
    if (data.safer_alternatives && data.safer_alternatives.length > 0) {
        const altsHtml = data.safer_alternatives.map(alt => `<li>${alt}</li>`).join('');
        document.getElementById('saferAlternatives').innerHTML = altsHtml;
        document.getElementById('alternativesSection').style.display = 'block';
    } else {
        document.getElementById('alternativesSection').style.display = 'none';
    }

    // Warning signs
    if (data.warning_signs && data.warning_signs.length > 0) {
        const warningsHtml = data.warning_signs.map(sign => `<li>${sign}</li>`).join('');
        document.getElementById('warningSigns').innerHTML = warningsHtml;
        document.getElementById('warningSignsSection').style.display = 'block';
    } else {
        document.getElementById('warningSignsSection').style.display = 'none';
    }

    // Caregiver summary
    document.getElementById('caregiverSummary').textContent = data.caregiver_summary;

    // Doctor consultation
    document.getElementById('consultDoctor').textContent = data.when_to_consult_doctor;

    const resultsContainer = document.getElementById('coachResults');
    resultsContainer.style.display = 'block';

    // Play audio response if available
    playResponseAudio(data, resultsContainer);
}

function resetCoach() {
    safetyQuestion.value = '';
    coachAge.value = '';
    removeCoachAudio();
    document.querySelector('#coachTab .input-section').style.display = 'block';
    document.getElementById('coachResults').style.display = 'none';
    document.getElementById('coachLoading').style.display = 'none';
    askQuestionBtn.disabled = true;
}

function copyCaregiverSummary() {
    const summary = document.getElementById('caregiverSummary').textContent;
    navigator.clipboard.writeText(summary).then(() => {
        alert('Summary copied to clipboard!');
    }).catch(err => {
        console.error('Failed to copy:', err);
    });
}

// =====================================================
// FEATURE 4: GROCERY LABEL ANALYZER
// =====================================================

const groceryDropZone = document.getElementById('groceryDropZone');
const groceryImageInput = document.getElementById('groceryImageInput');
const groceryPreview = document.getElementById('groceryPreview');
const groceryPreviewImage = document.getElementById('groceryPreviewImage');
const analyzeGroceryBtn = document.getElementById('analyzeGroceryBtn');

groceryDropZone.addEventListener('click', () => groceryImageInput.click());
groceryDropZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    groceryDropZone.classList.add('drag-over');
});
groceryDropZone.addEventListener('dragleave', () => {
    groceryDropZone.classList.remove('drag-over');
});
groceryDropZone.addEventListener('drop', (e) => {
    e.preventDefault();
    groceryDropZone.classList.remove('drag-over');
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('image/')) {
        handleGroceryImage(file);
    }
});

groceryImageInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) handleGroceryImage(file);
});

function handleGroceryImage(file) {
    groceryImageFile = file;
    const reader = new FileReader();
    reader.onload = (e) => {
        groceryPreviewImage.src = e.target.result;
        groceryDropZone.style.display = 'none';
        groceryPreview.style.display = 'block';
        analyzeGroceryBtn.disabled = false;
    };
    reader.readAsDataURL(file);
}

function removeGroceryImage() {
    groceryImageFile = null;
    groceryImageInput.value = '';
    groceryDropZone.style.display = 'flex';
    groceryPreview.style.display = 'none';
    analyzeGroceryBtn.disabled = true;
}

analyzeGroceryBtn.addEventListener('click', analyzeGrocery);

async function analyzeGrocery() {
    const language = document.getElementById('groceryLanguage').value;

    const formData = new FormData();
    formData.append('image', groceryImageFile);
    formData.append('language', language);

    document.getElementById('groceryLoading').style.display = 'block';
    document.querySelector('#groceryTab .input-section').style.display = 'none';

    try {
        const response = await fetch('/api/baby-safety/grocery-analysis', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) throw new Error('Analysis failed');

        const data = await response.json();
        displayGroceryResults(data);
    } catch (error) {
        console.error('Error:', error);
        alert('Failed to analyze grocery label. Please try again.');
        resetGrocery();
    } finally {
        document.getElementById('groceryLoading').style.display = 'none';
    }
}

function displayGroceryResults(data) {
    // Status
    const statusIcons = { safe: '✅', caution: '⚠️', avoid: '🚫' };
    const statusTexts = {
        safe: 'Safe Choice',
        caution: 'Consume with Caution',
        avoid: 'Not Recommended'
    };

    document.getElementById('groceryStatusIcon').textContent = statusIcons[data.safetyLevel] || '📦';
    document.getElementById('groceryStatusText').textContent = statusTexts[data.safetyLevel] || 'Analysis Result';

    // Product Info
    document.getElementById('groceryProductName').textContent = data.productName;
    document.getElementById('groceryVerdict').textContent = data.overallVerdict;

    // Nutrition Breakdown
    const nutritionHtml = Object.entries(data.nutritionBreakdown).map(([key, value]) => `
        <div class="nutrition-item">
            <span class="nutri-label">${key}</span>
            <span class="nutri-value">${value}</span>
        </div>
    `).join('');
    document.getElementById('groceryConstitution').innerHTML = nutritionHtml;

    // Allergens
    if (data.allergenWarnings && data.allergenWarnings.length > 0) {
        document.getElementById('allergenList').innerHTML = data.allergenWarnings.map(a => `<li>${a}</li>`).join('');
        document.getElementById('allergenSection').style.display = 'block';
    } else {
        document.getElementById('allergenSection').style.display = 'none';
    }

    // Marketing vs Reality
    document.getElementById('marketingAnalysis').textContent = data.marketingAnalysis;

    // Alternatives
    if (data.betterAlternatives && data.betterAlternatives.length > 0) {
        document.getElementById('groceryAlternatives').innerHTML = data.betterAlternatives.map(alt => `<li>${alt}</li>`).join('');
        document.getElementById('alternativesSectionGrocery').style.display = 'block';
    } else {
        document.getElementById('alternativesSectionGrocery').style.display = 'none';
    }

    document.getElementById('groceryResults').style.display = 'block';
}

function resetGrocery() {
    removeGroceryImage();
    document.querySelector('#groceryTab .input-section').style.display = 'block';
    document.getElementById('groceryResults').style.display = 'none';
    document.getElementById('groceryLoading').style.display = 'none';
}

// =====================================================
// AUDIO PLAYBACK HELPER
// =====================================================

/**
 * Play audio from base64 data if present in response
 * @param {Object} data - Response data that may contain audio_base64
 * @param {HTMLElement} container - Container to append audio player
 * @returns {HTMLAudioElement|null} Audio element if audio was played
 */
function playResponseAudio(data, container) {
    if (!data.audio_base64) {
        return null;
    }

    try {
        // Create audio element
        const audioData = `data:${data.audio_content_type || 'audio/mpeg'};base64,${data.audio_base64}`;
        const audio = new Audio(audioData);

        // Create audio player UI
        const audioPlayer = document.createElement('div');
        audioPlayer.className = 'audio-response-player';
        audioPlayer.innerHTML = `
            <div class="audio-player-header">
                <span class="audio-icon">🔊</span>
                <span class="audio-label">Listen to the response</span>
            </div>
            <audio controls autoplay>
                <source src="${audioData}" type="${data.audio_content_type || 'audio/mpeg'}">
                Your browser does not support audio playback.
            </audio>
        `;

        // Insert at the beginning of container
        container.insertBefore(audioPlayer, container.firstChild);

        return audio;
    } catch (error) {
        console.error('Failed to play audio:', error);
        return null;
    }
}
