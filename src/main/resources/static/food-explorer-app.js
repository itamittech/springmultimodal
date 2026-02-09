document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('storyForm');
    const generateBtn = document.getElementById('generateBtn');
    const loadingDiv = document.getElementById('loading');
    const resultCard = document.getElementById('resultCard');

    // Elements to update
    const storyTitle = document.getElementById('storyTitle');
    const storyText = document.getElementById('storyText');
    const funFactText = document.getElementById('funFactText');

    // File input preview (optional enhancement)
    const fileInput = document.getElementById('foodImage');
    const uploadPlaceholder = document.querySelector('.upload-placeholder');

    fileInput.addEventListener('change', (e) => {
        if (e.target.files.length > 0) {
            uploadPlaceholder.innerHTML = `<i class="fas fa-check-circle" style="color: var(--secondary-color)"></i> <span>${e.target.files[0].name}</span>`;
        }
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        // UI State: Loading
        generateBtn.classList.add('hidden');
        loadingDiv.classList.remove('hidden');
        resultCard.classList.add('hidden');

        try {
            const formData = new FormData(form);

            const response = await fetch('/api/food-explorer/generate-story', {
                method: 'POST',
                body: formData
            });

            if (!response.ok) {
                throw new Error('Something went wrong with the nutrition wizards!');
            }

            const data = await response.json();
            displayResult(data);

        } catch (error) {
            alert('Oh no! ' + error.message);
        } finally {
            // UI State: Reset
            generateBtn.classList.remove('hidden');
            loadingDiv.classList.add('hidden');
        }
    });

    function displayResult(data) {
        // Update Content
        storyTitle.textContent = data.foodName ? `The Legend of ${data.foodName}` : 'Your Magic Story';
        storyText.textContent = data.story;
        funFactText.textContent = data.funFact;

        // Update Audio Player (add timestamp to force reload)
        const audioPlayer = document.getElementById('storyAudio');
        audioPlayer.src = "/api/food-explorer/audio?t=" + new Date().getTime();
        audioPlayer.load();

        // Show Result
        resultCard.classList.remove('hidden');

        // Smooth scroll to result
        resultCard.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
});
