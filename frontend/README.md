# 💻 React Frontend Client (Vite + Tailwind v4)

## ⚡ Quickstart Setup

### 1. Install Dependencies
```bash
npm install
```

### 2. Configure Environment Variables
Copy the template configuration file:

```Bash
cp .env.example .env
```

### 3. Launch Development Server
```Bash
npm run dev
```

## 🎨 Styling Architecture
- This project implements the modern Tailwind CSS v4 specification.

- Standard PostCSS/Tailwind config files have been completely eliminated.

- Compilation is managed natively via the @tailwindcss/vite plugin registered inside vite.config.ts.

- Global utility layers are imported natively within src/index.css via @import "tailwindcss";.


---

## FINAL STEP: The Architecture Lockdown Commit

Once you have saved all the files above into their designated folders, open your terminal at the root directory (`D:\CDAC Project\Online-Examination-System`) and run this command sequence to lock down the baseline:

```bash
git add .
git commit -m "build: established complete institutional repository architecture and documentation baseline"
git push origin main
```