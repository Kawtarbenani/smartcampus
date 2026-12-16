import { createTheme } from '@mui/material/styles';

export const PRIMARY_MAIN = '#00674B';
export const BG_DEFAULT = '#F8FAFC';
export const BG_PAPER = '#FFFFFF';
export const BORDER_LIGHT = '#E2E8F0';
export const TEXT_PRIMARY = '#0F172A';
export const TEXT_SECONDARY = '#475569';

const theme = createTheme({
  palette: {
    primary: { main: PRIMARY_MAIN },
    background: { default: BG_DEFAULT, paper: BG_PAPER },
    text: { primary: TEXT_PRIMARY, secondary: TEXT_SECONDARY },
    divider: BORDER_LIGHT,
  },
  shape: { borderRadius: 10 },
  typography: {
    fontFamily: '"Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
    h4: { fontWeight: 700, fontSize: '1.5rem', letterSpacing: '-0.02em', color: TEXT_PRIMARY },
    h6: { fontWeight: 600, fontSize: '1.05rem', color: TEXT_PRIMARY },
  },
  components: {
    MuiContainer: {
      defaultProps: { maxWidth: false },
      styleOverrides: {
        root: {
          backgroundColor: 'transparent !important',
          border: 'none !important',
          boxShadow: 'none !important',
          padding: '0 !important',
        },
      },
    },
    MuiPaper: {
      defaultProps: { elevation: 0 },
      styleOverrides: {
        root: {
          backgroundColor: BG_PAPER,
          border: `1px solid ${BORDER_LIGHT}`,
          boxShadow: 'none',
        },
      },
    },
    MuiTextField: {
      defaultProps: { size: 'small' },
      styleOverrides: {
        root: { backgroundColor: '#FFFFFF' },
      },
    },
    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: 'none',
          fontWeight: 600,
          borderRadius: 8,
          boxShadow: 'none',
        },
      },
    },
    MuiTable: {
      styleOverrides: {
        root: {
          backgroundColor: BG_PAPER,
          border: `1px solid ${BORDER_LIGHT}`,
          borderRadius: 10,
          overflow: 'hidden',
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          fontWeight: 600,
          fontSize: '0.78rem',
          textTransform: 'uppercase',
          letterSpacing: '0.05em',
          color: TEXT_SECONDARY,
          backgroundColor: BG_DEFAULT,
          borderBottom: `1px solid ${BORDER_LIGHT}`,
        },
        body: {
          fontSize: '0.88rem',
          color: TEXT_PRIMARY,
          borderBottom: `1px solid ${BORDER_LIGHT}`,
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          '&:hover': { backgroundColor: '#F8FAFC' },
        },
      },
    },
    MuiTab: {
      styleOverrides: {
        root: { textTransform: 'none', fontWeight: 600 },
      },
    },
  },
});

export default theme;