/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,jsx}"
  ],
  theme: {
    extend: {
      colors: {
        // NexTalk brand palette
        brand: {
          50: '#eef4ff',
          100: '#dbe7fe',
          200: '#bfd3fe',
          300: '#93b4fd',
          400: '#608bfa',
          500: '#3b64f5',
          600: '#2846e9',
          700: '#2035d0',
          800: '#212fa8',
          900: '#212d84',
        },
        surface: {
          DEFAULT: '#0f172a',
          light: '#f8fafc'
        },
        sentiment: {
          positive: '#16a34a',
          neutral: '#64748b',
          frustrated: '#dc2626'
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        bubble: '0 1px 2px rgba(15, 23, 42, 0.06), 0 1px 1px rgba(15, 23, 42, 0.04)'
      }
    },
  },
  plugins: [],
}
