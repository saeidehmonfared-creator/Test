/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        teal: {
          500: '#05b3af',
          600: '#049995', // Slightly darker for hover states
          700: '#038683', // Even darker for active states
        },
      },
    },
  },
  plugins: [],
};
