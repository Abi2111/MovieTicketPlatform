import { createTheme } from '@mui/material/styles';

export default createTheme({
  palette: {
    mode: 'dark',
    primary: { main: '#1f8bff' },
    secondary: { main: '#F5C518' },
    error: { main: '#E50914' },
    background: { default: '#0a1220', paper: '#0e192d' },
  },
  shape: { borderRadius: 14 },
  typography: { fontFamily: "'Inter','Segoe UI',Roboto,Arial,sans-serif", button: { textTransform: 'none', fontWeight: 600 } },
  components: {
    MuiCssBaseline: { styleOverrides: { body: { backgroundColor: 'transparent' } } },
    MuiButton: { styleOverrides: { root: { borderRadius: 999 } } },
    MuiOutlinedInput: { styleOverrides: { root: { backgroundColor: '#0e192d' } } },
    MuiPaper: { styleOverrides: { root: { backgroundImage: 'none' } } },
  },
});
