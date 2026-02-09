// State management
let state = {
    imageFiles: [],
    audioFile: null,
    isRecording: false,
    mediaRecorder: null,
    audioChunks: [],
    recordingStartTime: null,
    recordingTimer: null,
    currentRecipe: null,
    recipeSuggestions: []
};

// DOM elements
const elements = {
    imageInput: document.getElementById('imageInput'),
    imageDropZone: document.getElementById('imageDropZone'),
    imagePreview: document.getElementById('imagePreview'),
    imagePreviewContainer: document.getElementById('imagePreviewContainer'),

    audioInput: document.getElementById('audioInput'),
    recordBtn: document.getElementById('recordBtn'),
    recordingStatus: document.getElementById('recordingStatus'),
    recordingTime: document.getElementById('recordingTime'),
    audioPreview: document.getElementById('audioPreview'),
    audioPlayer: document.getElementById('audioPlayer'),

    generateBtn: document.getElementById('generateBtn'),
    suggestRecipesBtn: document.getElementById('suggestRecipesBtn'),
    loadingState: document.getElementById('loadingState'),
    loadingMessage: document.getElementById('loadingMessage'),
    uploadSection: document.getElementById('uploadSection'),
    recipeSection: document.getElementById('recipeSection'),
    suggestionsSection: document.getElementById('suggestionsSection'),
    suggestionsList: document.getElementById('suggestionsList')
};

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    setupImageUpload();
    setupAudioRecording();
    setupGenerateButton();
});

// ========== IMAGE UPLOAD ==========
function setupImageUpload() {
    elements.imageDropZone.addEventListener('click', () => {
        elements.imageInput.click();
    });

    elements.imageInput.addEventListener('change', (e) => {
        handleImageFiles(Array.from(e.target.files));
    });

    elements.imageDropZone.addEventListener('dragover', (e) => {
        e.preventDefault();
        elements.imageDropZone.classList.add('drag-over');
    });

    elements.imageDropZone.addEventListener('dragleave', () => {
        elements.imageDropZone.classList.remove('drag-over');
    });

    elements.imageDropZone.addEventListener('drop', (e) => {
        e.preventDefault();
        elements.imageDropZone.classList.remove('drag-over');
        handleImageFiles(Array.from(e.dataTransfer.files));
    });
}

function handleImageFiles(files) {
    const imageFiles = files.filter(file => file.type.startsWith('image/'));

    if (imageFiles.length === 0) {
        alert('Please select valid image files');
        return;
    }

    state.imageFiles = imageFiles;
    displayImagePreviews();
    checkFormValidity();
}

function displayImagePreviews() {
    elements.imagePreviewContainer.innerHTML = '';

    state.imageFiles.forEach((file, index) => {
        const reader = new FileReader();
        reader.onload = (e) => {
            const imageWrapper = document.createElement('div');
            imageWrapper.className = 'image-preview-item';
            imageWrapper.innerHTML = `
                <img src="${e.target.result}" alt="Ingredient ${index + 1}">
                <button class="remove-single-btn" onclick="removeSingleImage(${index})" title="Remove this image">✕</button>
                <span class="image-number">${index + 1}</span>
            `;
            elements.imagePreviewContainer.appendChild(imageWrapper);
        };
        reader.readAsDataURL(file);
    });

    elements.imageDropZone.style.display = 'none';
    elements.imagePreview.style.display = 'block';
}

function removeSingleImage(index) {
    state.imageFiles.splice(index, 1);
    if (state.imageFiles.length === 0) {
        removeAllImages();
    } else {
        displayImagePreviews();
        checkFormValidity();
    }
}

function removeAllImages() {
    state.imageFiles = [];
    elements.imageInput.value = '';
    elements.imageDropZone.style.display = 'block';
    elements.imagePreview.style.display = 'none';
    checkFormValidity();
}

// ========== AUDIO RECORDING ==========
function setupAudioRecording() {
    elements.recordBtn.addEventListener('click', toggleRecording);
    elements.audioInput.addEventListener('change', (e) => {
        handleAudioFile(e.target.files[0]);
    });
}

async function toggleRecording() {
    if (state.isRecording) {
        stopRecording();
    } else {
        await startRecording();
    }
}

async function startRecording() {
    try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true });

        state.mediaRecorder = new MediaRecorder(stream);
        state.audioChunks = [];
        state.isRecording = true;
        state.recordingStartTime = Date.now();

        state.mediaRecorder.addEventListener('dataavailable', (event) => {
            state.audioChunks.push(event.data);
        });

        state.mediaRecorder.addEventListener('stop', () => {
            const audioBlob = new Blob(state.audioChunks, { type: 'audio/webm' });
            const audioFile = new File([audioBlob], 'recording.webm', { type: 'audio/webm' });
            handleAudioFile(audioFile);

            stream.getTracks().forEach(track => track.stop());
        });

        state.mediaRecorder.start();
        updateRecordingUI(true);
        startRecordingTimer();

    } catch (error) {
        console.error('Error accessing microphone:', error);
        alert('Could not access microphone. Please check permissions or upload an audio file instead.');
    }
}

function stopRecording() {
    if (state.mediaRecorder && state.isRecording) {
        state.mediaRecorder.stop();
        state.isRecording = false;
        updateRecordingUI(false);
        clearInterval(state.recordingTimer);
    }
}

function startRecordingTimer() {
    state.recordingTimer = setInterval(() => {
        const elapsed = Math.floor((Date.now() - state.recordingStartTime) / 1000);
        const minutes = Math.floor(elapsed / 60);
        const seconds = elapsed % 60;
        elements.recordingTime.textContent = `${minutes}:${seconds.toString().padStart(2, '0')}`;
    }, 1000);
}

function updateRecordingUI(isRecording) {
    if (isRecording) {
        elements.recordBtn.classList.add('recording');
        elements.recordBtn.innerHTML = '<span class="record-icon">⏹</span> Stop Recording';
        elements.recordingStatus.style.display = 'flex';
    } else {
        elements.recordBtn.classList.remove('recording');
        elements.recordBtn.innerHTML = '<span class="record-icon">⏺</span> Start Recording';
        elements.recordingStatus.style.display = 'none';
    }
}

function handleAudioFile(file) {
    if (!file || !file.type.startsWith('audio/')) {
        alert('Please select a valid audio file');
        return;
    }

    state.audioFile = file;

    const reader = new FileReader();
    reader.onload = (e) => {
        elements.audioPlayer.src = e.target.result;
        elements.audioPreview.style.display = 'block';
        checkFormValidity();
    };
    reader.readAsDataURL(file);
}

function removeAudio() {
    state.audioFile = null;
    elements.audioInput.value = '';
    elements.audioPreview.style.display = 'none';
    checkFormValidity();
}

// ========== FORM VALIDATION ==========
function checkFormValidity() {
    const hasImages = state.imageFiles.length > 0;
    const hasAudio = state.audioFile !== null;

    elements.generateBtn.disabled = !(hasImages && hasAudio);
    elements.suggestRecipesBtn.disabled = !hasImages;
}

// ========== RECIPE GENERATION ==========
function setupGenerateButton() {
    elements.generateBtn.addEventListener('click', generateRecipe);
    elements.suggestRecipesBtn.addEventListener('click', generateRecipeSuggestions);
}

async function generateRecipe() {
    if (state.imageFiles.length === 0 || !state.audioFile) {
        alert('Please upload both ingredients photo(s) and audio instructions');
        return;
    }

    document.querySelector('.button-group').style.display = 'none';
    elements.loadingState.style.display = 'block';
    elements.loadingMessage.textContent = 'Analyzing ingredients and creating age-appropriate recipe...';

    try {
        const formData = new FormData();
        state.imageFiles.forEach(file => {
            formData.append('ingredients', file);
        });
        formData.append('audio', state.audioFile);

        const response = await fetch('/api/baby-food/suggest', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(`Failed to generate recipe: ${error}`);
        }

        const recipe = await response.json();
        state.currentRecipe = recipe;
        displayRecipe(recipe);

    } catch (error) {
        console.error('Error generating recipe:', error);
        alert('Failed to generate baby food recipe. Please try again.');
        document.querySelector('.button-group').style.display = 'flex';
        elements.loadingState.style.display = 'none';
    }
}

async function generateRecipeSuggestions() {
    if (state.imageFiles.length === 0) {
        alert('Please upload at least one ingredient photo');
        return;
    }

    document.querySelector('.button-group').style.display = 'none';
    elements.loadingState.style.display = 'block';
    elements.loadingMessage.textContent = 'Generating unique recipe ideas from your ingredients...';

    try {
        const formData = new FormData();
        state.imageFiles.forEach(file => {
            formData.append('ingredients', file);
        });

        const response = await fetch('/api/baby-food/suggest-recipes', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(`Failed to generate recipe suggestions: ${error}`);
        }

        const suggestions = await response.json();
        state.recipeSuggestions = suggestions;
        displayRecipeSuggestions(suggestions);

    } catch (error) {
        console.error('Error generating recipe suggestions:', error);
        alert('Failed to generate recipe suggestions. Please try again.');
        document.querySelector('.button-group').style.display = 'flex';
        elements.loadingState.style.display = 'none';
    }
}

// ========== RECIPE DISPLAY ==========
function displayRecipe(recipe) {
    elements.uploadSection.style.display = 'none';
    elements.recipeSection.style.display = 'block';

    // Basic info
    document.getElementById('recipeTitle').textContent = recipe.title;
    document.getElementById('recipeDescription').textContent = recipe.description;

    // Baby-specific info
    document.getElementById('ageRange').textContent = recipe.age_range;
    document.getElementById('developmentalStage').textContent = recipe.developmental_stage;
    document.getElementById('texture').textContent = recipe.texture;
    document.getElementById('portionSize').textContent = recipe.portion_size;

    // Allergens
    const allergenSection = document.getElementById('allergenSection');
    if (recipe.allergens && recipe.allergens.length > 0 && recipe.allergens[0].toLowerCase() !== 'none') {
        allergenSection.style.display = 'block';
        document.getElementById('allergenList').textContent = recipe.allergens.join(', ');
        document.getElementById('allergenGuidance').textContent = recipe.allergen_guidance;
    } else {
        allergenSection.style.display = 'none';
    }

    // Safety warnings
    const safetySection = document.getElementById('safetySection');
    const safetyWarnings = document.getElementById('safetyWarnings');
    if (recipe.safety_warnings && recipe.safety_warnings.length > 0) {
        safetySection.style.display = 'block';
        safetyWarnings.innerHTML = '';
        recipe.safety_warnings.forEach(warning => {
            const li = document.createElement('li');
            li.textContent = warning;
            safetyWarnings.appendChild(li);
        });
    } else {
        safetySection.style.display = 'none';
    }

    // Meta info
    document.getElementById('prepTime').textContent = recipe.prep_time || 'N/A';
    document.getElementById('cookTime').textContent = recipe.cook_time || 'N/A';
    document.getElementById('servings').textContent = recipe.servings || 'N/A';
    document.getElementById('flavorProfile').textContent = recipe.flavor_profile || 'N/A';

    // Nutrition
    const keyNutrients = document.getElementById('keyNutrients');
    keyNutrients.innerHTML = '';
    recipe.key_nutrients.forEach(nutrient => {
        const badge = document.createElement('span');
        badge.className = 'nutrient-badge';
        badge.textContent = nutrient;
        keyNutrients.appendChild(badge);
    });
    document.getElementById('nutritionalBenefits').textContent = recipe.nutritional_benefits;

    // Ingredients
    const ingredientsList = document.getElementById('ingredientsList');
    ingredientsList.innerHTML = '';
    recipe.ingredients.forEach(ingredient => {
        const li = document.createElement('li');
        li.textContent = ingredient;
        ingredientsList.appendChild(li);
    });

    // Instructions
    const instructionsList = document.getElementById('instructionsList');
    instructionsList.innerHTML = '';
    recipe.instructions.forEach(instruction => {
        const li = document.createElement('li');
        li.textContent = instruction;
        instructionsList.appendChild(li);
    });

    // Storage
    document.getElementById('storageInstructions').textContent = recipe.storage_instructions;
    document.getElementById('shelfLife').textContent = recipe.shelf_life;

    // Parent tips
    const tipsList = document.getElementById('tipsList');
    tipsList.innerHTML = '';
    recipe.parent_tips.forEach(tip => {
        const li = document.createElement('li');
        li.textContent = tip;
        tipsList.appendChild(li);
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });
}

// ========== RECIPE ACTIONS ==========
function copyRecipe() {
    const recipe = state.currentRecipe;
    if (!recipe) return;

    const text = formatRecipeAsText(recipe);
    navigator.clipboard.writeText(text).then(() => {
        alert('Baby food recipe copied to clipboard!');
    });
}

function downloadRecipe() {
    const recipe = state.currentRecipe;
    if (!recipe) return;

    const text = formatRecipeAsText(recipe);
    const blob = new Blob([text], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${recipe.title.replace(/\s+/g, '_')}.txt`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}

function shareRecipe() {
    const recipe = state.currentRecipe;
    if (!recipe) return;

    const text = `Baby Food Recipe: ${recipe.title}\n\nAge: ${recipe.age_range}\nTexture: ${recipe.texture}\n\n${recipe.description}`;

    if (navigator.share) {
        navigator.share({
            title: recipe.title,
            text: text,
            url: window.location.href
        }).catch(err => console.log('Share cancelled'));
    } else {
        copyRecipe();
        alert('Recipe copied to clipboard! Share it anywhere you like.');
    }
}

function formatRecipeAsText(recipe) {
    return `
${recipe.title}
${'='.repeat(recipe.title.length)}

${recipe.description}

👶 AGE RANGE: ${recipe.age_range}
🍼 DEVELOPMENTAL STAGE: ${recipe.developmental_stage}
🥄 TEXTURE: ${recipe.texture}
📏 PORTION SIZE: ${recipe.portion_size}
😋 FLAVOR: ${recipe.flavor_profile}

⏱️ PREP TIME: ${recipe.prep_time}
🔥 COOK TIME: ${recipe.cook_time}
🍽️ SERVINGS: ${recipe.servings}

💪 KEY NUTRIENTS:
${recipe.key_nutrients.map(n => `  • ${n}`).join('\n')}

NUTRITIONAL BENEFITS:
${recipe.nutritional_benefits}

${recipe.allergens && recipe.allergens.length > 0 && recipe.allergens[0].toLowerCase() !== 'none' ? `⚠️ ALLERGENS: ${recipe.allergens.join(', ')}\n${recipe.allergen_guidance}\n` : ''}

${recipe.safety_warnings && recipe.safety_warnings.length > 0 ? `🛡️ SAFETY WARNINGS:\n${recipe.safety_warnings.map(w => `  ⚠️ ${w}`).join('\n')}\n` : ''}

INGREDIENTS:
${recipe.ingredients.map((ing, i) => `  ${i + 1}. ${ing}`).join('\n')}

INSTRUCTIONS:
${recipe.instructions.map((inst, i) => `  ${i + 1}. ${inst}`).join('\n')}

🧊 STORAGE:
${recipe.storage_instructions}
Shelf Life: ${recipe.shelf_life}

💡 PARENT TIPS:
${recipe.parent_tips.map(tip => `  • ${tip}`).join('\n')}

---
Generated with Baby Food Recipe Generator
⚠️ Always consult your pediatrician before introducing new foods
    `.trim();
}

// ========== RECIPE SUGGESTIONS DISPLAY ==========
function displayRecipeSuggestions(suggestions) {
    elements.uploadSection.style.display = 'none';
    elements.loadingState.style.display = 'none';
    elements.suggestionsSection.style.display = 'block';

    elements.suggestionsList.innerHTML = '';

    suggestions.forEach((recipe, index) => {
        const card = document.createElement('div');
        card.className = 'suggestion-card';
        card.innerHTML = `
            <div class="suggestion-header">
                <h3>${recipe.title}</h3>
                <span class="age-badge-small">${recipe.age_range}</span>
            </div>
            <p class="suggestion-description">${recipe.description}</p>
            <div class="suggestion-meta">
                <span>⏱️ ${recipe.prep_time} + ${recipe.cook_time}</span>
                <span>🥄 ${recipe.texture}</span>
                <span>🍽️ ${recipe.servings}</span>
            </div>
            <div class="suggestion-nutrients">
                <strong>Key Nutrients:</strong>
                <div class="nutrient-tags">
                    ${recipe.key_nutrients.map(n => `<span class="nutrient-tag">${n}</span>`).join('')}
                </div>
            </div>
            <button class="view-recipe-btn" onclick="viewFullRecipe(${index})">
                View Full Recipe →
            </button>
        `;
        elements.suggestionsList.appendChild(card);
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function viewFullRecipe(index) {
    const recipe = state.recipeSuggestions[index];
    state.currentRecipe = recipe;
    elements.suggestionsSection.style.display = 'none';
    displayRecipe(recipe);
}

// ========== RESET FORM ==========
function resetForm() {
    state.imageFiles = [];
    state.audioFile = null;
    state.currentRecipe = null;
    state.recipeSuggestions = [];

    removeAllImages();
    removeAudio();
    document.querySelector('.button-group').style.display = 'flex';
    elements.loadingState.style.display = 'none';
    elements.uploadSection.style.display = 'block';
    elements.recipeSection.style.display = 'none';
    elements.suggestionsSection.style.display = 'none';

    window.scrollTo({ top: 0, behavior: 'smooth' });
}
