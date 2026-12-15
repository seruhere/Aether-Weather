# ☁️ Aether Weather

> Weather, elevated. A beautiful, fast, and calm weather experience — current conditions, hourly outlook, and multi-day forecast in one clean view.

[License](https://img.shields.io/badge/license-MIT-blue.svg)
[Status](https://img.shields.io/badge/status-active-success.svg)
[PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)

---

## ✨ Features

- **At-a-glance widget** — Day, date, time, and current weather in one card
- **Current conditions** — Temperature, feels-like, condition, humidity, wind, pressure, visibility, UV
- **Hourly forecast** — Next 24–48 hours with temperature curve and precipitation chance
- **7-day forecast** — High / low, condition icons, and rain chance for the week ahead
- **Location search** — Search any city in the world, plus use your current location
- **Beautiful sky** — Background / theme that adapts to weather and time of day
- **Responsive design** — Looks great on mobile, tablet, and desktop
- **Fast & lightweight** — No heavy dependencies, no clutter

## 🖼️ Preview

| Widget | Forecast |
| :---: | :---: |
| Day, date, time + current weather | 5–7 day prediction with icons & high/low |

> Add screenshots here: `docs/screenshot-widget.png` and `docs/screenshot-forecast.png`

## 🚀 Getting Started

### Prerequisites

- [Node.js](https://nodejs.org/) 18+ (if web) **or** [Flutter](https://flutter.dev/) 3.x (if mobile) — use the section that matches your setup
- A weather API key (see [Configuration](#️-configuration))

### 1. Clone the repo

```bash
git clone https://github.com/seruhere/Aether-Weather.git
cd Aether-Weather
```

### 2. Install dependencies

```bash
# Web (Next.js / React / Vite — pick one)
npm install
```

```bash
# Flutter (if using Flutter)
flutter pub get
```

### 3. Configure environment

Create a `.env` file in the project root:

```env
# Example — replace with your provider
WEATHER_API_KEY=your_api_key_here
WEATHER_API_BASE_URL=https://api.open-meteo.com/v1/forecast
DEFAULT_LAT=23.68
DEFAULT_LON=86.96
DEFAULT_CITY=Asansol
```

> Never commit your real `.env` file. See `.env.example` for the template.

### 4. Run locally

```bash
# Web
npm run dev
# Open http://localhost:3000
```

```bash
# Flutter
flutter run
```

## 🗂️ Project Structure

```
Aether-Weather/
├── README.md
├── .env.example
├── docs/
│   ├── screenshot-widget.png
│   └── screenshot-forecast.png
├── src/                  # App source (components, pages/screens, hooks)
│   ├── components/
│   │   ├── WeatherWidget.jsx
│   │   ├── HourlyForecast.jsx
│   │   └── DailyForecast.jsx
│   ├── services/
│   │   └── weather.js      # API calls, parsing, units
│   └── utils/
│       └── format.js       # Date / time / temp formatting
└── public/
    └── icons/              # Weather condition icons
```

> If your folder layout is different, update this tree to match your actual repo.

## ⚙️ Configuration

| Variable | Description | Default |
| :--- | :--- | :--- |
| `WEATHER_API_KEY` | API key for your weather provider | — |
| `WEATHER_API_BASE_URL` | Base URL for forecast API | Open-Meteo |
| `DEFAULT_LAT` / `DEFAULT_LON` | Fallback coordinates | — |
| `DEFAULT_CITY` | Fallback city name shown in widget | — |

### Units

- Temperature: `°C` / `°F` toggle
- Wind: `km/h` / `mph`
- Time format: `12h` / `24h`

## 🧩 How It Works

1. **Locate** — User searches a city or grants location permission.
2. **Fetch** — App calls the forecast API for current + hourly + daily data.
3. **Parse** — Raw API data is normalized into `current`, `hourly[]`, and `daily[]`.
4. **Render** — Widget shows day/date/time + current weather, and a list/grid shows the next days' prediction.

## 🛠️ Tech Stack

- **Frontend:** React / Next.js *or* Flutter — update to match your repo
- **Styling:** Tailwind CSS / Material
- **Data:** Open-Meteo / OpenWeatherMap — update to match your provider
- **Icons:** Custom weather icons / Lucide / Weather Icons

## 📱 Usage

- Search for a city to see its weather instantly.
- Tap a day in the forecast to see its hourly breakdown.
- Toggle °C / °F from the widget settings.
- Allow location access to auto-load weather for where you are.

## 🤝 Contributing

Contributions are welcome!

1. Fork the repo
2. Create a branch: `git checkout -b feature/my-feature`
3. Commit: `git commit -m "Add my feature"`
4. Push: `git push origin feature/my-feature`
5. Open a Pull Request

Please keep PRs focused, add screenshots for UI changes, and update this README if you change setup steps.

## 🗺️ Roadmap

- [ ] Weather alerts & severe weather warnings
- [ ] Air Quality Index (AQI)
- [ ] Sunrise / sunset & moon phase
- [ ] Saved / favourite locations
- [ ] Widgets for home screen / lock screen
- [ ] Offline caching & PWA support

## 📄 License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

## 👤 Author

**Serma Murmu** — [@seruhere](https://github.com/seruhere)

Built with ❤️ for everyone who checks the sky before they step out.

---

⭐ If you like Aether Weather, give it a star on GitHub!
