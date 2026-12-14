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
    fontFamily: '"Inter", "Segoe UI", Roboto, sans-serif',
    h4: { fontWeight: 700, color: TEXT_PRIMARY },
    h6: { fontWeight: 600, color: TEXT_PRIMARY },
  },
  components: {
    MuiPaper: {
      defaultProps: { elevation: 0 },
      styleOverrides: {
        root: {
          border: `1px solid ${BORDER_LIGHT}`,
        },
      },
    },
    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: 'none',
          fontWeight: 600,
          boxShadow: 'none',
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          fontWeight: 700,
          color: TEXT_SECONDARY,
          backgroundColor: BG_DEFAULT,
        },
      },
    },
  },
});

export default theme;