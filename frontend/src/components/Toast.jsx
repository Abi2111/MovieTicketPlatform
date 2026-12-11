import { createContext, useCallback, useContext, useState } from 'react';
import { Alert, Snackbar } from '@mui/material';

const ToastContext = createContext(() => {});
export const useToast = () => useContext(ToastContext);

export function ToastProvider({ children }) {
  const [state, setState] = useState({ open: false, message: '', severity: 'info' });
  const toast = useCallback((message, severity = 'info') => setState({ open: true, message, severity }), []);
  return (
    <ToastContext.Provider value={toast}>
      {children}
      <Snackbar open={state.open} autoHideDuration={3500} onClose={() => setState((s) => ({ ...s, open: false }))}
                anchorOrigin={{ vertical: 'top', horizontal: 'center' }}>
        <Alert severity={state.severity} variant="filled" onClose={() => setState((s) => ({ ...s, open: false }))}>{state.message}</Alert>
      </Snackbar>
    </ToastContext.Provider>
  );
}
