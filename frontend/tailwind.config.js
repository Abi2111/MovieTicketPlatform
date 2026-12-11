/** Palette follows the reference UI (deep navy + electric blue). Spec colours kept as accent/danger. */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: { 950: '#070d19', 900: '#0a1220', 800: '#0e192d', 700: '#122240', 600: '#18315a', 500: '#1f4278' },
        brand: { DEFAULT: '#1f8bff', glow: '#4aa8ff', dark: '#0d5fc2' },
        accent: '#F5C518',     // yellow  (ratings)
        danger: '#E50914',     // red     (cancel / errors)
        surface: '#141414',
      },
      boxShadow: { glow: '0 0 18px rgba(31,139,255,.55)' },
    },
  },
  plugins: [],
};
