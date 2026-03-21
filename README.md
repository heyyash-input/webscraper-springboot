# ⚡ WebScraper — Spring Boot + Jsoup

> Extract **images**, **links**, and **videos** from any public website via a clean REST API and a modern frontend UI.

Built with **Java 24 · Spring Boot 4.0.1 · Jsoup 1.22.1 · Thymeleaf**

---

## 📋 Table of Contents

- [What It Does](#-what-it-does)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Architecture Overview](#-architecture-overview)
- [How a Request Flows](#-how-a-request-flows-step-by-step)
- [Every File Explained](#-every-file-explained)
  - [WebScrappingApplication.java](#1-webscrappingapplicationjava)
  - [ScrapeController.java](#2-scrapecontrollerjava)
  - [ScraperService.java](#3-scraperservicejava)
  - [ScrapeResponse.java](#4-scraperesponsejava)
  - [GlobalExceptionHandler.java](#5-globalexceptionhandlerjava)
  - [index.html (Frontend)](#6-indexhtml-frontend)
- [API Reference](#-api-reference)
- [How to Clone & Run](#-how-to-clone--run)
- [Common Errors & Fixes](#-common-errors--fixes)
- [What to Build Next](#-what-to-build-next)

---

## 🔍 What It Does

You paste a URL into the UI (or call the API directly). The backend fetches that page's raw HTML using **Jsoup**, parses every `<img>`, `<a>`, and `<video>` tag, and returns a structured JSON response. The frontend renders the results as an image grid, a scrollable link list, and embedded video players.

```
User pastes URL  →  Frontend calls API  →  Spring Boot fetches page
→  Jsoup parses HTML  →  JSON response  →  UI renders results
```

---

## 🛠 Tech Stack

| Layer | Technology | Why |
|---|---|---|
| Language | Java 24 | Latest LTS features |
| Framework | Spring Boot 4.0.1 | Auto-config, embedded Tomcat |
| HTML Parsing | Jsoup 1.22.1 | Best-in-class HTML scraping for Java |
| Template Engine | Thymeleaf | Serves the frontend HTML |
| Web Server | Tomcat 11 (embedded) | Ships inside the JAR, no separate install |
| Build Tool | Maven | Dependency management |
| Frontend | Vanilla HTML/CSS/JS | Zero build step needed |

---

## 📁 Project Structure

```
WebScrapping/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/WebScrapping/
│       │       │
│       │       ├── WebScrappingApplication.java   ← Entry point
│       │       │
│       │       ├── Controller/
│       │       │   └── ScrapeController.java      ← Handles HTTP requests
│       │       │
│       │       ├── Service/
│       │       │   └── ScraperService.java        ← Core scraping logic
│       │       │
│       │       ├── model/
│       │       │   └── ScrapeResponse.java        ← Data container (POJO)
│       │       │
│       │       └── exception/
│       │           └── GlobalExceptionHandler.java ← Catches all errors
│       │
│       └── resources/
│           ├── templates/
│           │   └── index.html                     ← Frontend UI
│           └── application.properties             ← App config
│
├── pom.xml                                        ← Maven dependencies
└── README.md
```

---

## 🏗 Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        BROWSER (User)                           │
│                                                                 │
│   ┌──────────────────────────────────────────────────────────┐  │
│   │  index.html  (Thymeleaf template, served by Spring Boot) │  │
│   │                                                          │  │
│   │  [ URL Input ] ──onclick──► fetch("/api/scrape?url=...") │  │
│   │                                                          │  │
│   │  Renders: Image Grid | Links List | Video Players        │  │
│   └──────────────────────┬───────────────────────────────────┘  │
└─────────────────────────-│───────────────────────────────────────┘
                           │  HTTP GET  /api/scrape?url=...
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                   SPRING BOOT APPLICATION                        │
│                                                                  │
│  ┌───────────────────┐      ┌────────────────────────────────┐   │
│  │  ScrapeController │─────►│       ScraperService           │   │
│  │  @RestController  │      │  @Service                      │   │
│  │                   │      │                                │   │
│  │  GET /api/scrape  │      │  1. Validate URL               │   │
│  │  @RequestParam url│      │  2. Jsoup.connect(url).get()   │   │
│  │                   │      │  3. Parse img / a / video tags │   │
│  │  Returns:         │◄─────│  4. Return ScrapeResponse      │   │
│  │  ScrapeResponse   │      └────────────────────────────────┘   │
│  │  (as JSON)        │                                           │
│  └───────────────────┘                                           │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │  GlobalExceptionHandler  (@RestControllerAdvice)         │    │
│  │  Catches any exception → returns clean JSON error        │    │
│  └──────────────────────────────────────────────────────────┘    │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
                           │
                           │  Jsoup makes HTTP request to target website
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                    TARGET WEBSITE                                 │
│          (e.g. https://books.toscrape.com)                       │
│                                                                  │
│   Returns raw HTML ──► Jsoup parses it into a Document object   │
└──────────────────────────────────────────────────────────────────┘
```

---

## 🔄 How a Request Flows — Step by Step

This is the complete journey when a user types a URL and clicks **Scrape**:

```
STEP 1 — Browser
────────────────
User clicks "Scrape"
  │
  └─► JavaScript calls:
      fetch(`/api/scrape?url=${encodeURIComponent(url)}`)
      (encodeURIComponent converts special chars so URL is safe to send)


STEP 2 — Spring Boot receives the request
──────────────────────────────────────────
HTTP GET arrives at Tomcat (port 8080)
  │
  └─► DispatcherServlet reads the path: /api/scrape
        │
        └─► Routes to: ScrapeController.scrape()


STEP 3 — Controller
────────────────────
ScrapeController.scrape(@RequestParam String url)
  │
  ├─► @RequestParam binds ?url=... from query string into method argument
  │
  └─► Calls: scraperService.webScrape(url)
      (controller does NO logic — just delegates to service)


STEP 4 — Service validates input
─────────────────────────────────
ScraperService.webScrape(url)
  │
  ├─► Check: url is null or blank?
  │     YES → throw IllegalArgumentException("URL cannot be empty")
  │
  └─► Check: starts with http:// or https://?
        NO  → throw IllegalArgumentException("URL must start with...")


STEP 5 — Jsoup fetches the page
────────────────────────────────
Jsoup.connect(url)
  .userAgent("Mozilla/5.0 (Windows NT 10.0...)")  ← pretend to be a browser
  .header("Accept-Language", "en-US,en;q=0.9")
  .timeout(8000)                                   ← give up after 8 seconds
  .get()                                           ← fires actual HTTP GET
  │
  └─► Returns: Document object (entire parsed HTML of the target page)


STEP 6 — Parsing the Document
───────────────────────────────
Images:
  doc.select("img[src]")              ← CSS selector: all <img> with src attr
    │
    └─► img.absUrl("src")             ← converts relative "/img/photo.jpg"
                                         to absolute "https://site.com/img/photo.jpg"

Links:
  doc.select("a[href]")               ← all <a> tags that have an href
    │
    └─► link.absUrl("href")           ← same absolute URL conversion

Videos:
  doc.select("video[src]")            ← <video src="..."> style
  doc.select("video source[src]")     ← <video><source src="..."> style
    │
    └─► source.absUrl("src")


STEP 7 — Build and return response
────────────────────────────────────
ScrapeResponse response = new ScrapeResponse();
response.setTitle(doc.title());       ← page <title> tag content
response.setUrl(url);                 ← echo back the scraped URL
response.setImages(images);           ← List<String> of image URLs
response.setLinks(links);             ← List<String> of link URLs
response.setVideo(videos);            ← List<String> of video URLs

return response;
  │
  └─► Spring's Jackson library converts ScrapeResponse → JSON automatically
      because controller has @RestController


STEP 8 — JSON arrives at browser
──────────────────────────────────
{
  "url":    "https://books.toscrape.com",
  "title":  "All products | Books to Scrape",
  "images": ["https://...", "https://...", ...],
  "links":  ["https://...", "https://...", ...],
  "video":  []
}
  │
  └─► JavaScript renders:
        data.images → <img> grid
        data.links  → scrollable list of <a> tags
        data.video  → <video controls> players


STEP 9 — If anything goes wrong
─────────────────────────────────
Any exception thrown in Controller or Service
  │
  └─► GlobalExceptionHandler catches it
        │
        ├─► MissingServletRequestParameterException → 400 {"error": "Missing param: url"}
        ├─► IllegalArgumentException               → 400 {"error": "URL cannot be empty"}
        └─► RuntimeException (403, timeout, etc.)  → 502 {"error": "Site blocked request"}
```

---

## 📄 Every File Explained

### 1. `WebScrappingApplication.java`

```java
@SpringBootApplication
public class WebScrappingApplication {
    public static void main(String[] args) {
        SpringApplication.run(WebScrappingApplication.class, args);
    }
}
```

**What it does:** This is the entry point — the `main()` method that Java runs first.

`@SpringBootApplication` is a shortcut that combines three annotations:
- `@Configuration` — this class can define beans
- `@EnableAutoConfiguration` — Spring Boot reads your dependencies (Jsoup, Thymeleaf, etc.) and automatically configures itself
- `@ComponentScan` — scans the `com.WebScrapping` package and registers every `@Controller`, `@Service`, `@Repository` it finds as a Spring Bean

`SpringApplication.run(...)` starts the embedded Tomcat server, loads the application context, and begins listening on port 8080.

---

### 2. `ScrapeController.java`

```java
@RestController
@RequestMapping("/api")
public class ScrapeController {

    @Autowired
    private ScraperService scraperService;

    @GetMapping("/scrape")
    public ScrapeResponse scrape(@RequestParam String url) {
        return scraperService.webScrape(url);
    }
}
```

**What each annotation does:**

```
@RestController
    = @Controller (makes this a web controller, registers with DispatcherServlet)
    + @ResponseBody (return value is automatically serialized to JSON)

@RequestMapping("/api")
    → all routes in this class are prefixed with /api

@Autowired
    → Spring injects (provides) the ScraperService instance automatically
       You don't write: new ScraperService() — Spring manages it

@GetMapping("/scrape")
    → this method handles: GET /api/scrape

@RequestParam String url
    → reads the ?url=... part of the query string into the `url` variable
```

**Why the controller has zero logic:**
Following the Single Responsibility Principle — the controller's only job is to receive HTTP, call the service, and return the result. Business logic lives in the Service layer so it can be tested and reused independently.

---

### 3. `ScraperService.java`

```java
@Service
public class ScraperService {

    private static final String USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ...";

    public ScrapeResponse webScrape(String url) {

        // ── GUARD CLAUSES ──────────────────────────────────────────
        if (url == null || url.isBlank())
            throw new IllegalArgumentException("URL cannot be empty");

        if (!url.startsWith("http://") && !url.startsWith("https://"))
            throw new IllegalArgumentException("URL must start with http:// or https://");

        try {
            // ── FETCH PAGE ─────────────────────────────────────────
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .timeout(8000)
                    .get();

            // ── PARSE IMAGES ───────────────────────────────────────
            List<String> images = new ArrayList<>();
            for (Element img : doc.select("img[src]")) {
                String src = img.absUrl("src");
                if (!src.isEmpty()) images.add(src);
            }

            // ── PARSE LINKS ────────────────────────────────────────
            List<String> links = new ArrayList<>();
            for (Element link : doc.select("a[href]")) {
                String href = link.absUrl("href");
                if (!href.isEmpty()) links.add(href);
            }

            // ── PARSE VIDEOS ───────────────────────────────────────
            List<String> videos = new ArrayList<>();
            for (Element video : doc.select("video[src]")) {
                String src = video.absUrl("src");
                if (!src.isEmpty()) videos.add(src);
            }
            for (Element source : doc.select("video source[src]")) {
                String src = source.absUrl("src");
                if (!src.isEmpty()) videos.add(src);
            }

            // ── BUILD RESPONSE ─────────────────────────────────────
            ScrapeResponse response = new ScrapeResponse();
            response.setTitle(doc.title());
            response.setUrl(url);
            response.setImages(images);
            response.setLinks(links);
            response.setVideo(videos);
            return response;

        } catch (HttpStatusException e) {
            throw new RuntimeException("Site blocked request — HTTP " + e.getStatusCode());
        } catch (IOException e) {
            throw new RuntimeException("Failed to reach URL: " + e.getMessage());
        }
    }
}
```

**Why `userAgent` matters:**

```
Without userAgent → Jsoup sends:  User-Agent: Java/24.0.1
                    Server sees:  "This is a bot" → returns 403 Forbidden

With userAgent    → Jsoup sends:  User-Agent: Mozilla/5.0 (Windows NT...)
                    Server sees:  "This is Chrome on Windows" → returns 200 OK
```

**Why `absUrl()` instead of `attr("src")`:**

```
HTML on page:    <img src="/images/book.jpg">
attr("src"):     /images/book.jpg          ← BROKEN — relative path
absUrl("src"):   https://books.toscrape.com/images/book.jpg  ← CORRECT
```

**Why two video selectors:**

```html
Style 1 — direct src:           <video src="movie.mp4">
Style 2 — nested source tag:    <video><source src="movie.mp4" type="video/mp4"></video>

Most websites use Style 2. Without the second selector,
you'd find almost no videos on real sites.
```

---

### 4. `ScrapeResponse.java`

```java
@Data  // Lombok: generates getters, setters, toString, equals, hashCode
public class ScrapeResponse {
    private String url;
    private String title;
    private List<String> images;
    private List<String> video;
    private List<String> links;
}
```

**What happens when Spring returns this object:**

```
Java Object                     JSON (sent to browser)
────────────────────────────    ──────────────────────────────────────
ScrapeResponse {            →   {
  url    = "https://..."          "url":    "https://...",
  title  = "Books to Scrape"      "title":  "Books to Scrape",
  images = ["https://a.jpg"]      "images": ["https://a.jpg"],
  links  = ["https://page2"]      "links":  ["https://page2"],
  video  = []                     "video":  []
}                               }

This conversion is done automatically by Jackson (included in
spring-boot-starter-web). You write zero serialization code.
```

> ⚠️ **Important:** The field is named `video` (not `videos`). Your frontend JavaScript must use `data.video` — using `data.videos` returns `undefined` and silently shows nothing.

---

### 5. `GlobalExceptionHandler.java`

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParam(
            MissingServletRequestParameterException ex) {
        return ResponseEntity.status(400)
                .body(Map.of("error", "Missing parameter: " + ex.getParameterName()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArg(
            IllegalArgumentException ex) {
        return ResponseEntity.status(400)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(
            RuntimeException ex) {
        return ResponseEntity.status(502)
                .body(Map.of("error", ex.getMessage()));
    }
}
```

**How `@RestControllerAdvice` works:**

```
Normal flow (no exception):
  Request → Controller → Service → Response ✓

Flow with exception (without handler):
  Request → Controller → Service → throws Exception
                                         │
                                         └─► Spring default: ugly HTML error page
                                             {"timestamp":...,"status":500,"error":"Internal..."}

Flow with exception (WITH GlobalExceptionHandler):
  Request → Controller → Service → throws Exception
                                         │
                                         └─► @RestControllerAdvice intercepts
                                                   │
                                                   └─► Returns clean JSON:
                                                       {"error": "Site blocked — HTTP 403"}
```

**Why order matters — most specific first:**

```
IllegalArgumentException ──────────────────────► caught here  ✓
MissingServletRequestParameterException ────────► caught here  ✓
RuntimeException ───────────────────────────────► caught here  ✓
  (IllegalArgumentException extends RuntimeException,
   so if RuntimeException was FIRST it would catch everything
   and the specific handlers below it would never run)
```

---

### 6. `index.html` (Frontend)

The frontend has 4 responsibilities:

```
┌─────────────────────────────────────────────────────────────┐
│  1. INPUT VALIDATION (before any network call)              │
│     • Is the URL field empty?                               │
│     • Does it start with http:// or https://?              │
│     → Shows error message instantly, no API call made       │
├─────────────────────────────────────────────────────────────┤
│  2. API CALL via fetch()                                    │
│     fetch(`/api/scrape?url=${encodeURIComponent(url)}`)     │
│     • encodeURIComponent() encodes & ? = # in the URL       │
│       so they don't break the query string                  │
│     • Checks res.ok — if false, parses error JSON and throws│
├─────────────────────────────────────────────────────────────┤
│  3. LOADING STATE                                           │
│     • Disables the button (prevents double-clicks)          │
│     • Shows spinner / loading bar                           │
│     • Changes button text to "Scraping..."                  │
├─────────────────────────────────────────────────────────────┤
│  4. RENDER RESULTS                                          │
│     data.images → <img> tiles in a CSS grid                 │
│     data.links  → numbered rows in a scrollable panel       │
│     data.video  → <video controls> players                  │
│     • Uses data.video (NOT data.videos — field name matters)│
│     • onerror on <img>: hides broken images silently        │
│     • escHtml() on all URLs — prevents XSS attacks          │
└─────────────────────────────────────────────────────────────┘
```

**The XSS protection function:**

```javascript
function escHtml(str) {
    return str
        .replace(/&/g, "&amp;")   // & → &amp;
        .replace(/"/g, "&quot;")  // " → &quot;
        .replace(/</g, "&lt;")    // < → &lt;
        .replace(/>/g, "&gt;");   // > → &gt;
}

// Why this matters:
// A scraped URL could contain: javascript:alert('hacked')
// Without escaping: <img src="javascript:alert('hacked')">  ← XSS!
// With escaping:    <img src="javascript:alert(&#x27;hacked&#x27;)">  ← safe
```

---

## 🌐 API Reference

### `GET /api/scrape`

Scrapes a public URL and returns all extractable content.

**Request**

```
GET /api/scrape?url=https://books.toscrape.com
```

| Parameter | Type | Required | Description |
|---|---|---|---|
| `url` | String | Yes | Full URL including `http://` or `https://` |

**Success Response — 200 OK**

```json
{
  "url":    "https://books.toscrape.com",
  "title":  "All products | Books to Scrape",
  "images": [
    "https://books.toscrape.com/media/cache/2c/da/2cdad67c44b.jpg",
    "https://books.toscrape.com/media/cache/8c/04/8c048532e1a.jpg"
  ],
  "links": [
    "https://books.toscrape.com/catalogue/page-2.html",
    "https://books.toscrape.com/catalogue/a-light-in-the-attic_1000/index.html"
  ],
  "video": []
}
```

**Error Responses**

| Scenario | Status | Response |
|---|---|---|
| No `?url=` param | `400` | `{"error": "Missing parameter: url"}` |
| Empty URL | `400` | `{"error": "URL cannot be empty"}` |
| No http/https | `400` | `{"error": "URL must start with http://..."}` |
| Site returns 403 | `502` | `{"error": "Site blocked request — HTTP 403"}` |
| Connection timeout | `502` | `{"error": "Failed to reach URL: timeout"}` |

---

## 🚀 How to Clone & Run

### Prerequisites

```
✓ Java 17 or higher  (project uses Java 24)
✓ Maven 3.6+
✓ Git
```

### Step 1 — Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/WebScrapper.git
cd WebScrapper
```

### Step 2 — Run with Maven

```bash
./mvnw spring-boot:run
```

Or on Windows:

```bash
mvnw.cmd spring-boot:run
```

### Step 3 — Open in browser

```
http://localhost:8080
```

You should see the Web Content Extractor UI. Try scraping:
- `https://books.toscrape.com` — great for images and links
- `https://quotes.toscrape.com` — clean text-heavy site
- `https://news.ycombinator.com` — Hacker News

### Step 4 — Test the API directly (optional)

```bash
curl "http://localhost:8080/api/scrape?url=https://books.toscrape.com"
```

Or open in browser:
```
http://localhost:8080/api/scrape?url=https://books.toscrape.com
```

---

## ❗ Common Errors & Fixes

### Error: `HTTP 403 Forbidden`

```
org.jsoup.HttpStatusException: HTTP error fetching URL. Status=403
```

**Cause:** The target website detected a bot and blocked the request.

**Fix:** The `userAgent` in `ScraperService` is already set to mimic Chrome. However, some sites (like `claude.ai`, `instagram.com`) use advanced bot protection that Jsoup cannot bypass. Use scraping-friendly sites like `books.toscrape.com` for testing.

---

### Error: `Connection timed out`

**Cause:** The target site is too slow or unreachable within 8 seconds.

**Fix:** Increase timeout in `ScraperService`:
```java
.timeout(15000)  // 15 seconds
```

---

### Error: `Port 8080 already in use`

**Cause:** Another process is using port 8080.

**Fix:** Change port in `application.properties`:
```properties
server.port=9090
```

---

### Images show as broken in UI

**Cause:** Some images use lazy-loading JS (`data-src` instead of `src`). Jsoup doesn't execute JavaScript.

**Fix in service** — also select `data-src`:
```java
for (Element img : doc.select("img[data-src]")) {
    String src = img.absUrl("data-src");
    if (!src.isEmpty()) images.add(src);
}
```

---

## 🔮 What to Build Next

These additions will make this project interview-ready and deployable:

```
Priority 1 — Database (most impactful for interviews)
──────────────────────────────────────────────────────
Add spring-boot-starter-data-jpa + H2/MySQL
Create ScrapeHistory entity
Save every scrape result with timestamp
Add GET /api/history endpoint to retrieve past scrapes

Priority 2 — Unit Tests
────────────────────────
Add spring-boot-starter-test
Test ScraperService validation logic
Test GlobalExceptionHandler responses
Test Controller with MockMvc

Priority 3 — Deployment
─────────────────────────
Run mvn clean package → generates target/WebScrapping.jar
Deploy free to Railway.app or Render.com
Your live URL: https://webscrapper.railway.app

Priority 4 — Async Scraping
────────────────────────────
Add @Async on webScrape() for large sites
Return job ID immediately, poll for results
Prevents request timeouts on slow target sites
```

---

## 👤 Author

**Yash Patil**

Built as a learning project while studying Spring Boot, REST APIs, and web scraping with Java.

---

## 📜 License

This project is open source and available under the [MIT License](LICENSE).
