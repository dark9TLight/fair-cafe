/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        cafe: {
          50: '#fdf8f0',
          100: '#f9edda',
          200: '#f2d7b0',
          300: '#e9bc7d',
          400: '#e09d4a',
          500: '#c8822e',
          600: '#a56624',
          700: '#844e1f',
          800: '#6d411f',
          900: '#5c371c',
        },
      },
    },
  },
  plugins: [],
};
