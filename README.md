# 🍳 AI Recipe Creator & Baby Food Generator

A Spring Boot application that combines **food photography analysis** and **voice instructions** to automatically generate professional recipes and age-appropriate baby food recommendations. Built with Spring AI 2.0.0-M2 and OpenAI's GPT-4o and Whisper models.

## 🎯 The Problem It Solves

### For Home Cooks & Bloggers
Home cooks and food bloggers spend significant time manually formatting recipes. This app lets you:
1. **Upload a photo** of your finished dish
2. **Record or upload audio** describing how you made it
3. **Get a professional recipe** with ingredients, instructions, timing, and tips

### For Parents
Parents struggle to create safe, age-appropriate baby food recipes with available ingredients. This app helps by:
1. **Uploading photos** of available ingredients (pantry items, baby food products, fresh produce)
2. **Recording audio** with baby's age, allergies, preferences, and dietary needs
3. **Getting expert-verified baby food recipes** with safety warnings, nutritional info, and storage guidance

Perfect for food bloggers, home cooks, recipe apps, new parents, and anyone who wants to create nutritious meals without the guesswork.

## ✨ Features

### Recipe Creator
- 🖼️ **Image Analysis**: AI identifies dish type, cuisine, and visual details
- 🎙️ **Audio Transcription**: Converts your spoken recipe into text using Whisper
- 🤖 **Smart Recipe Generation**: Combines visual and audio data into structured recipes
- 📋 **Export Options**: Copy, download, or share recipes

### Baby Food Generator 👶
- 🥕 **Ingredient Recognition**: AI identifies ingredients from photos and checks baby-safety
- 🎙️ **Parental Context**: Transcribes audio with baby's age, allergies, and preferences
- 🍼 **Age-Appropriate Recipes**: Certified pediatric nutritionist-level recommendations
- ⚠️ **Safety-First Approach**: Built-in warnings for allergens, choking hazards, and age restrictions
- 📊 **Nutritional Insights**: Key nutrients, developmental benefits, and portion guidance
- 🧊 **Storage Instructions**: Detailed refrigerator/freezer guidelines and shelf life

### General Features
- 🎨 **Beautiful UI**: Minimalist web interfaces with drag-and-drop and audio recording
- 📱 **Responsive Design**: Works seamlessly on desktop and mobile
- 🚀 **Built with Spring Boot 4.0.2** and **Spring AI 2.0.0-M2**

## 🎬 Demo

### Recipe Creator Demo
1. **Upload a dish photo** (e.g., pasta carbonara)
2. **Record yourself saying:**
   > "This is my carbonara recipe. You'll need 400g spaghetti, 200g guanciale, 4 egg yolks, 100g pecorino romano, and black pepper. Cook the pasta, crisp the guanciale, mix eggs with cheese, then toss everything together off heat..."
3. **Get a professional recipe** with:
   - Auto-generated title and description
   - Organized ingredients list
   - Step-by-step instructions
   - Prep/cook time estimates
   - Cuisine type identification
   - Chef's tips

### Baby Food Generator Demo 👶
1. **Upload a photo** of available ingredients (e.g., sweet potatoes, avocado, baby cereal)
2. **Record yourself saying:**
   > "My baby is 8 months old. She's already tried sweet potato and avocado separately with no issues. No known allergies. I want to introduce her to new textures and make something nutritious for her."
3. **Get an age-appropriate baby food recipe** with:
   - Safety-verified ingredient combinations
   - Age-appropriate texture guidance (e.g., "Smooth mash with tiny soft lumps")
   - Allergen warnings and introduction guidance
   - Nutritional benefits for development
   - Portion sizes and serving counts
   - Storage and freezer instructions
   - Parental feeding tips

## 📋 Prerequisites

- **Java 21** or higher
- **Maven 3.6+** (or use the included Maven wrapper)
- **OpenAI API Key** (for GPT-4o and Whisper access)

## 🚀 Quick Start

### 1. Clone and navigate

```bash
git clone <your-repository-url>
cd multimodal
```

### 2. Set up your OpenAI API key

Create a `.env` file in the project root:

```properties
OPENAI_API_KEY=your-openai-api-key-here
```

Or set it as an environment variable:

**Linux/Mac:**
```bash
export OPENAI_API_KEY=your-openai-api-key-here
```

**Windows:**
```cmd
set OPENAI_API_KEY=your-openai-api-key-here
```

### 3. Build and run

```bash
./mvnw clean install
./mvnw spring-boot:run
```

### 4. Open your browser

Navigate to:
- **Recipe Creator**: http://localhost:8080
- **Baby Food Generator**: http://localhost:8080/baby-food.html

## 🎨 How to Use

### Recipe Creator Web Interface

1. Open **http://localhost:8080** in your browser
2. Upload a photo of your dish (drag & drop or click to browse)
3. Either:
   - Click "Start Recording" and describe your recipe
   - Or upload a pre-recorded audio file
4. Click "Generate Recipe ✨"
5. View your beautifully formatted recipe
6. Copy, download, or share!

### Baby Food Generator Web Interface 👶

1. Open **http://localhost:8080/baby-food.html** in your browser
2. Upload a photo of available ingredients (pantry items, produce, baby food)
3. Either:
   - Click "Start Recording" and describe baby's age, allergies, and needs
   - Or upload a pre-recorded audio file
4. Click "Generate Baby Food Recipe 🍼"
5. View safe, age-appropriate recipe with nutritional guidance
6. Copy or download the recipe!

### Recipe Creator API Endpoint

**Endpoint:** `POST /api/recipe/create`

**Request:**
- Content-Type: `multipart/form-data`
- Parameters:
  - `image` (file) - Photo of the dish
  - `audio` (file) - Audio recording of cooking instructions

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/recipe/create \
  -F "image=@dish-photo.jpg" \
  -F "audio=@cooking-instructions.mp3"
```

**Response:**
```json
{
  "title": "Classic Pasta Carbonara",
  "description": "A creamy Roman pasta dish with crispy guanciale, egg yolks, and pecorino romano cheese, perfectly coated on al dente spaghetti.",
  "prep_time": "10 minutes",
  "cook_time": "20 minutes",
  "servings": "4 servings",
  "cuisine_type": "Italian",
  "ingredients": [
    "400g spaghetti",
    "200g guanciale, cut into small pieces",
    "4 large egg yolks",
    "100g pecorino romano cheese, freshly grated",
    "Freshly ground black pepper to taste",
    "Salt for pasta water"
  ],
  "instructions": [
    "Bring a large pot of salted water to boil and cook the spaghetti until al dente.",
    "While the pasta cooks, cut the guanciale into small pieces and cook in a pan until crispy.",
    "In a bowl, whisk together the egg yolks and grated pecorino romano cheese.",
    "When pasta is ready, drain and add to the pan with guanciale.",
    "Remove pan from heat and add the egg-cheese mixture, tossing quickly to create a creamy sauce.",
    "Season generously with freshly ground black pepper and serve immediately."
  ],
  "chef_tips": [
    "The key is to toss the pasta off heat so the eggs don't scramble",
    "Use the starchy pasta water to adjust sauce consistency if needed",
    "Traditional carbonara uses guanciale, not bacon"
  ]
}
```

### Baby Food Generator API Endpoint 👶

**Endpoint:** `POST /api/baby-food/suggest`

**Request:**
- Content-Type: `multipart/form-data`
- Parameters:
  - `ingredients` (file) - Photo of available ingredients
  - `audio` (file) - Audio recording of baby's age, allergies, and needs

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/baby-food/suggest \
  -F "ingredients=@pantry-items.jpg" \
  -F "audio=@baby-info.mp3"
```

**Response:**
```json
{
  "title": "Sweet Potato Avocado Mash (8+ months)",
  "description": "A creamy, nutrient-rich mash combining vitamin-packed sweet potato with healthy fats from avocado, perfect for babies transitioning to lumpy textures.",
  "age_range": "8-10 months",
  "developmental_stage": "Transitioning to lumpy textures",
  "texture": "Smooth mashed with tiny soft lumps",
  "portion_size": "3-4 tablespoons per meal",
  "servings": "4-5 servings",
  "key_nutrients": [
    "Vitamin A",
    "Vitamin C",
    "Healthy Fats (Omega-3)",
    "Fiber",
    "Potassium"
  ],
  "nutritional_benefits": "Vitamin A supports vision and immune development, healthy fats aid brain growth, fiber promotes digestive health.",
  "allergens": ["None"],
  "allergen_guidance": "This recipe contains no common allergens. Safe introduction for most babies.",
  "safety_warnings": [
    "Always supervise while feeding",
    "Check temperature before serving",
    "Introduce avocado first time? Watch for reactions for 3-5 days"
  ],
  "prep_time": "10 minutes",
  "cook_time": "15 minutes",
  "ingredients": [
    "1 medium sweet potato (about 200g), peeled and cubed",
    "1/2 ripe avocado",
    "2-3 tablespoons breast milk, formula, or water for consistency"
  ],
  "instructions": [
    "Steam or boil sweet potato cubes until very soft (15 minutes). Test with fork - should mash easily.",
    "Drain and let cool slightly for 2-3 minutes.",
    "Mash sweet potato with a fork until smooth.",
    "Add avocado and mash together, leaving tiny soft lumps for texture practice.",
    "Add breast milk/formula/water gradually until desired consistency (should be thick but not dry).",
    "Let cool to room temperature and test temperature before serving."
  ],
  "storage_instructions": "Store in airtight BPA-free containers. Refrigerate immediately. For freezing, use ice cube trays or small portions.",
  "shelf_life": "Fridge: 3 days, Freezer: 3 months",
  "parent_tips": [
    "Avocado browns quickly - add lemon juice if storing",
    "Freeze in 3-tablespoon portions for easy meal prep",
    "Can add a pinch of cinnamon for variety (9+ months)",
    "Warm frozen portions in warm water bath, not microwave"
  ],
  "flavor_profile": "Naturally sweet from potato with creamy, mild avocado. Babies typically love this combination!"
}
```

## 🏗️ Project Structure

```
multimodal/
├── src/
│   ├── main/
│   │   ├── java/com/example/multimodal/
│   │   │   ├── controller/
│   │   │   │   ├── RecipeController.java         # Recipe API endpoint
│   │   │   │   ├── BabyFoodController.java       # Baby food API endpoint
│   │   │   │   └── MultiModalController.java     # Legacy multimodal endpoints
│   │   │   ├── service/
│   │   │   │   ├── RecipeService.java            # Recipe generation logic
│   │   │   │   ├── BabyFoodService.java          # Baby food recipe logic
│   │   │   │   ├── VisionService.java            # Image analysis service
│   │   │   │   └── AudioService.java             # Audio transcription service
│   │   │   ├── dto/
│   │   │   │   ├── RecipeResponse.java           # Recipe data structure
│   │   │   │   └── BabyFoodRecipeResponse.java   # Baby food recipe structure
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java                # Application configuration
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java   # Error handling
│   │   │   └── MultimodalApplication.java        # Main application
│   │   └── resources/
│   │       ├── application.properties             # Configuration
│   │       └── static/
│   │           ├── index.html                     # Recipe creator UI
│   │           ├── styles.css                     # Recipe creator styles
│   │           ├── app.js                         # Recipe creator logic
│   │           ├── baby-food.html                 # Baby food UI
│   │           ├── baby-food-styles.css           # Baby food styles
│   │           └── baby-food-app.js               # Baby food logic
│   └── test/
│       └── java/com/example/multimodal/
│           └── MultimodalApplicationTests.java
├── pom.xml
├── CLAUDE.md                                      # AI assistant instructions
└── README.md
```

## 🔧 Configuration

Configuration is in `src/main/resources/application.properties`:

```properties
spring.application.name=multimodal

# Import .env file
spring.config.import=optional:file:.env[.properties]

# OpenAI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4o

# File Upload Limits (10MB max)
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## 🛠️ Technology Stack

- **Spring Boot 4.0.2** - Modern Java web framework
- **Spring AI 2.0.0-M2** - AI integration framework
- **OpenAI GPT-4o** - Vision and language model
- **OpenAI Whisper** - Audio transcription
- **Java 21** - Programming language
- **Maven** - Build and dependency management
- **Vanilla JavaScript** - Frontend (no frameworks!)
- **CSS3** - Minimalist responsive design

## 🎨 UI Features

### Recipe Creator Interface
- **Modern gradient design** with purple theme
- **Drag & drop** image upload
- **Live audio recording** with visual timer
- **Responsive layout** - mobile and desktop friendly
- **Recipe export** - Copy, download as .txt, or share
- **Loading animations** for better UX

### Baby Food Interface 👶
- **Soft pastel design** optimized for tired parents
- **Drag & drop** ingredient photo upload
- **Audio recording** with clear instructions
- **Safety-first display** - allergen warnings highlighted
- **Nutritional highlights** - key nutrients and benefits
- **Storage guide** - refrigerator and freezer instructions
- **Export options** - Copy or download recipes

### Both Interfaces
- **Error handling** with user-friendly messages
- **Mobile-first responsive design**
- **Accessibility features** for all users

## 📦 Supported File Formats

### Images
- JPEG/JPG, PNG, GIF, WebP
- Maximum size: 10MB

### Audio
- MP3, WAV, M4A, WebM, MPEG, MPGA
- Maximum size: 10MB

## 🧪 Development

### Run tests
```bash
./mvnw test
```

### Build for production
```bash
./mvnw clean package
java -jar target/multimodal-0.0.1-SNAPSHOT.jar
```

### Compile only
```bash
./mvnw clean compile
```

## 🚨 Error Handling

- **File too large (>10MB)**: Returns `413 Content Too Large`
- **Invalid file format**: Returns `400 Bad Request`
- **Missing API key**: Application fails to start with helpful message
- **AI processing errors**: Returns `500 Internal Server Error` with details

## 💡 Use Cases

### Recipe Creator
1. **Food Bloggers** - Quickly format recipes from cooking sessions
2. **Home Cooks** - Share family recipes without tedious typing
3. **Recipe Apps** - User-generated content with consistent formatting
4. **Cooking Classes** - Document recipes from live demonstrations
5. **Social Media** - Create shareable recipe content for Instagram/TikTok

### Baby Food Generator 👶
1. **New Parents** - Safe, nutritionist-approved recipes using pantry staples
2. **Daycare Centers** - Age-appropriate meal planning with allergen tracking
3. **Pediatric Nutritionists** - Quick recipe suggestions for client consultations
4. **Baby Food Brands** - Recipe content generation for marketing materials
5. **Parenting Apps** - Personalized baby feeding recommendations
6. **Meal Prep Services** - Custom baby food subscription boxes

## 🔒 Environment Variables

| Variable | Description | Required |
|----------|-------------|----------|
| `OPENAI_API_KEY` | Your OpenAI API key | ✅ Yes |

Get your API key at: https://platform.openai.com/api-keys

## 🐛 Troubleshooting

**"API key not found"**
- Ensure `.env` file exists with `OPENAI_API_KEY=your-key`
- Or set environment variable before running

**"File too large"**
- Maximum file size is 10MB
- Compress your image or audio file

**"Application won't start"**
- Check Java version: `java -version` (must be 21+)
- Verify Maven installation: `./mvnw -v`
- Check if port 8080 is available

**"Microphone not working"**
- Browser needs microphone permissions
- Use HTTPS or localhost (HTTP works on localhost only)
- Or upload a pre-recorded audio file instead

**"Recipe generation failed"**
- Ensure audio clearly describes ingredients and steps
- Check that image is of food (not blurry/corrupted)
- Verify OpenAI API has sufficient credits

## 🌟 Future Enhancements

### Recipe Creator
- [ ] Support multiple languages
- [ ] Detailed nutrition calculation
- [ ] Ingredient substitution suggestions
- [ ] Recipe difficulty rating
- [ ] Video support for cooking demos
- [ ] User accounts and saved recipes
- [ ] Social sharing with preview cards
- [ ] Export to PDF with images
- [ ] Integration with shopping list apps

### Baby Food Generator 👶
- [ ] Growth tracking integration (weight, height percentiles)
- [ ] Allergen introduction schedules (pediatrician-approved)
- [ ] Batch cooking guides for meal prep
- [ ] Nutrition targets by age (iron, calcium, protein goals)
- [ ] Photo progress journal (baby's feeding journey)
- [ ] Integration with baby apps (Huckleberry, Wonder Weeks)
- [ ] Multi-language support for global parents
- [ ] Texture progression roadmap (puree → chunks → finger foods)
- [ ] Family recipe adaptation (scale adult meals to baby portions)
- [ ] Community recipe sharing with safety verification

## 📄 License

This project is licensed under the MIT License.

## 🤝 Contributing

Contributions welcome! Please:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📞 Support

For issues and questions:
- Open an issue in the repository
- Check the [Troubleshooting](#-troubleshooting) section
- Review Spring AI docs: https://docs.spring.io/spring-ai/reference/

---

**Built with ❤️ using Spring Boot, Spring AI, and OpenAI**

*Transform your cooking photos and voice notes into professional recipes in seconds!*

*Create safe, nutritionist-approved baby food recipes from pantry ingredients!* 👶✨
