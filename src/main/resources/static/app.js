// State management
let state = {
    imageFile: null,
    audioFile: null,
    isRecording: false,
    mediaRecorder: null,
    audioChunks: [],
    recordingStartTime: null,
    recordingTimer: null,
    currentRecipe: null
};

// DOM elements
const elements = {
    imageInput: document.getElementById('imageInput'),
    imageDropZone: document.getElementById('imageDropZone'),
    imagePreview: document.getElementById('imagePreview'),
    imagePreviewImg: document.getElementById('imagePreviewImg'),

    audioInput: document.getElementById('audioInput'),
    recordBtn: document.getElementById('recordBtn'),
    recordingStatus: document.getElementById('recordingStatus'),
    recordingTime: document.getElementById('recordingTime'),
    audioPreview: document.getElementById('audioPreview'),
    audioPlayer: document.getElementById('audioPlayer'),

    generateBtn: document.getElementById('generateBtn'),
    loadingState: document.getElementById('loadingState'),
    uploadSection: document.getElementById('uploadSection'),
    recipeSection: document.getElementById('recipeSection')
};

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    setupImageUpload();
    setupAudioRecording();
    setupGenerateButton();
});

// ========== IMAGE UPLOAD ==========
function setupImageUpload() {
    // Click to browse
    elements.imageDropZone.addEventListener('click', () => {
        elements.imageInput.click();
    });

    // File selection
    elements.imageInput.addEventListener('change', (e) => {
        handleImageFile(e.target.files[0]);
    });

    // Drag and drop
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
        handleImageFile(e.dataTransfer.files[0]);
    });
}

function handleImageFile(file) {
    if (!file || !file.type.startsWith('image/')) {
        alert('Please select a valid image file');
        return;
    }

    state.imageFile = file;

    // Show preview
    const reader = new FileReader();
    reader.onload = (e) => {
        elements.imagePreviewImg.src = e.target.result;
        elements.imageDropZone.style.display = 'none';
        elements.imagePreview.style.display = 'block';
        checkFormValidity();
    };
    reader.readAsDataURL(file);
}

function removeImage() {
    state.imageFile = null;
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

            // Stop all tracks
            stream.getTracks().forEach(track => track.stop());
        });

        state.mediaRecorder.start();
        updateRecordingUI(true);
        startRecordingTimer();

    } catch (error) {
        console.error('Error accessing microphone:', error);
        alert('Could not access microphone. Please check permissions.');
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

    // Show audio player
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
    const isValid = state.imageFile && state.audioFile;
    elements.generateBtn.disabled = !isValid;
}

// ========== RECIPE GENERATION ==========
function setupGenerateButton() {
    elements.generateBtn.addEventListener('click', generateRecipe);
}

async function generateRecipe() {
    if (!state.imageFile || !state.audioFile) {
        alert('Please upload both an image and audio recording');
        return;
    }

    // Show loading state
    elements.generateBtn.style.display = 'none';
    elements.loadingState.style.display = 'block';

    try {
        const formData = new FormData();
        formData.append('image', state.imageFile);
        formData.append('audio', state.audioFile);

        const response = await fetch('/api/recipe/create', {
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
        alert('Failed to generate recipe. Please try again.');
        elements.generateBtn.style.display = 'block';
        elements.loadingState.style.display = 'none';
    }
}

// ========== RECIPE DISPLAY ==========
function displayRecipe(recipe) {
    // Hide upload section, show recipe section
    elements.uploadSection.style.display = 'none';
    elements.recipeSection.style.display = 'block';

    // Populate recipe data
    document.getElementById('recipeTitle').textContent = recipe.title;
    document.getElementById('recipeDescription').textContent = recipe.description;
    document.getElementById('prepTime').textContent = recipe.prep_time || 'N/A';
    document.getElementById('cookTime').textContent = recipe.cook_time || 'N/A';
    document.getElementById('servings').textContent = recipe.servings || 'N/A';
    document.getElementById('cuisineType').textContent = recipe.cuisine_type || 'N/A';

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

    // Chef's Tips (optional)
    const tipsSection = document.getElementById('tipsSection');
    const tipsList = document.getElementById('tipsList');
    if (recipe.chef_tips && recipe.chef_tips.length > 0) {
        tipsSection.style.display = 'block';
        tipsList.innerHTML = '';
        recipe.chef_tips.forEach(tip => {
            const li = document.createElement('li');
            li.textContent = tip;
            tipsList.appendChild(li);
        });
    } else {
        tipsSection.style.display = 'none';
    }

    // Scroll to top
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

// ========== RECIPE ACTIONS ==========
function copyRecipe() {
    const recipe = state.currentRecipe;
    if (!recipe) return;

    const text = formatRecipeAsText(recipe);
    navigator.clipboard.writeText(text).then(() => {
        alert('Recipe copied to clipboard!');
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

    const text = `Check out this recipe: ${recipe.title}\n\n${recipe.description}`;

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

CUISINE: ${recipe.cuisine_type}
PREP TIME: ${recipe.prep_time}
COOK TIME: ${recipe.cook_time}
SERVINGS: ${recipe.servings}

INGREDIENTS:
${recipe.ingredients.map((ing, i) => `  ${i + 1}. ${ing}`).join('\n')}

INSTRUCTIONS:
${recipe.instructions.map((inst, i) => `  ${i + 1}. ${inst}`).join('\n')}

${recipe.chef_tips && recipe.chef_tips.length > 0 ? `\nCHEF'S TIPS:\n${recipe.chef_tips.map(tip => `  • ${tip}`).join('\n')}` : ''}

---
Generated with AI Recipe Creator
    `.trim();
}

// ========== RESET FORM ==========
function resetForm() {
    // Clear state
    state.imageFile = null;
    state.audioFile = null;
    state.currentRecipe = null;

    // Reset UI
    removeImage();
    removeAudio();
    elements.generateBtn.style.display = 'block';
    elements.loadingState.style.display = 'none';
    elements.uploadSection.style.display = 'block';
    elements.recipeSection.style.display = 'none';

    // Scroll to top
    window.scrollTo({ top: 0, behavior: 'smooth' });
}
