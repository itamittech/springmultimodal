# 🍳 AI Recipe Creator

A Spring Boot application that combines **food photography analysis** and **voice cooking instructions** to automatically generate beautifully formatted recipes. Built with Spring AI 2.0.0-M2 and OpenAI's GPT-4o and Whisper models.

## 🎯 The Problem It Solves

Home cooks and food bloggers spend significant time manually formatting recipes. This app lets you:
1. **Upload a photo** of your finished dish
2. **Record or upload audio** describing how you made it
3. **Get a professional recipe** with ingredients, instructions, timing, and tips

Perfect for food bloggers, home cooks, recipe apps, and anyone who wants to share their culinary creations without the tedious formatting work.

## ✨ Features

- 🖼️ **Image Analysis**: AI identifies dish type, cuisine, and visual details
- 🎙️ **Audio Transcription**: Converts your spoken recipe into text using Whisper
- 🤖 **Smart Recipe Generation**: Combines visual and audio data into structured recipes
- 🎨 **Beautiful UI**: Minimalist web interface with drag-and-drop and audio recording
- 📱 **Responsive Design**: Works seamlessly on desktop and mobile
- 📋 **Export Options**: Copy, download, or share recipes
- 🚀 **Built with Spring Boot 4.0.2** and **Spring AI 2.0.0-M2**

## 🎬 Demo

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

Navigate to: **http://localhost:8080**

You'll see the Recipe Creator interface!

## 🎨 How to Use

### Web Interface (Recommended)

1. Open **http://localhost:8080** in your browser
2. Upload a photo of your dish (drag & drop or click to browse)
3. Either:
   - Click "Start Recording" and describe your recipe
   - Or upload a pre-recorded audio file
4. Click "Generate Recipe ✨"
5. View your beautifully formatted recipe
6. Copy, download, or share!

### API Endpoint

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

## 🏗️ Project Structure

```
multimodal/
├── src/
│   ├── main/
│   │   ├── java/com/example/multimodal/
│   │   │   ├── controller/
│   │   │   │   └── RecipeController.java         # Recipe API endpoint
│   │   │   ├── service/
│   │   │   │   ├── RecipeService.java            # Recipe generation logic
│   │   │   │   ├── VisionService.java            # Image analysis service
│   │   │   │   └── AudioService.java             # Audio transcription service
│   │   │   ├── dto/
│   │   │   │   └── RecipeResponse.java           # Recipe data structure
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java                # Application configuration
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java   # Error handling
│   │   │   └── MultimodalApplication.java        # Main application
│   │   └── resources/
│   │       ├── application.properties             # Configuration
│   │       └── static/
│   │           ├── index.html                     # Web UI
│   │           ├── styles.css                     # Minimalist design
│   │           └── app.js                         # Frontend logic
│   └── test/
│       └── java/com/example/multimodal/
│           └── MultimodalApplicationTests.java
├── pom.xml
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

- **Modern gradient design** with purple theme
- **Drag & drop** image upload
- **Live audio recording** with visual timer
- **Responsive layout** - mobile and desktop friendly
- **Recipe export** - Copy, download as .txt, or share
- **Loading animations** for better UX
- **Error handling** with user-friendly messages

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

1. **Food Bloggers** - Quickly format recipes from cooking sessions
2. **Home Cooks** - Share family recipes without tedious typing
3. **Recipe Apps** - User-generated content with consistent formatting
4. **Cooking Classes** - Document recipes from live demonstrations
5. **Social Media** - Create shareable recipe content for Instagram/TikTok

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

Potential features to add:
- [ ] Support multiple languages
- [ ] Nutrition calculation
- [ ] Ingredient substitution suggestions
- [ ] Recipe difficulty rating
- [ ] Video support
- [ ] User accounts and saved recipes
- [ ] Social sharing with preview cards
- [ ] Export to PDF with images
- [ ] Integration with shopping list apps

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

*Transform your cooking photos and voice notes into professional recipes in seconds!* ✨
