# homework (Java + Selenium + TestNG)

This project contains end-to-end UI automation tests using **Selenium WebDriver + TestNG**.

Tests validate:
- searching wallpapers by keyword
- detecting free vs premium wallpapers (crown icon)
- downloading a free wallpaper and verifying file download
- handling cookie popups and random Google vignette ads (auto close)

---

## Requirements (one-time)
- **Java 17+**
- **Google Chrome**
- Internet access (Maven downloads dependencies, WebDriverManager downloads driver)

---

## BASE_URL Setup (one-time)

The project requires environment variable:

- `BASE_URL` → website base address (example: `https://yourwebsite.net`)

### Windows (CMD)
```bat
setx BASE_URL "https://www.yourwebsite.net"
```
### macOS (zsh)
```zsh
echo 'export BASE_URL="https://www.yourwebsite.net"' >> ~/.zshrc
source ~/.zshrc
echo $BASE_URL
```

---

## Run tests (one line)

### Windows (CMD)
```bat
cd C:\Users\YourUser\IdeaProjects\homework
.\mvnw clean test
```
### macOS (zsh)
```zsh
cd ~/IdeaProjects/homework
./mvnw clean test
```
