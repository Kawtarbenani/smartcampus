import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  Container, Typography, Table, TableBody, TableCell, TableHead,
  TableRow, TextField, Button, Alert, Box, Chip, FormControl, InputLabel, Select, MenuItem
} from '@mui/material';
import { enseignantService } from '../services/enseignantService';

export default function SaisieNotes() {
  const { moduleId } = useParams();
  const navigate = useNavigate();

  const [modules, setModules] = useState([]);
  const [rows, setRows] = useState([]);
  const [moduleInfo, setModuleInfo] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [savingId, setSavingId] = useState(null);

  useEffect(() => {
    const loadData = async () => {
      try {
        setError('');
        setSuccess('');
        const mods = await enseignantService.getMesModules();
        setModules(mods);

        if (mods.length === 0) {
          setModuleInfo(null);
          setRows([]);
          return;
        }

        const activeModuleId = moduleId || String(mods[0].moduleId);
        const mod = mods.find(m => String(m.moduleId) === String(activeModuleId));
        setModuleInfo(mod || null);

        if (!mod) {
          setRows([]);
          setError('Module introuvable ou non affecté à cet enseignant.');
          return;
        }

        const [etudiants, notes] = await Promise.all([
          enseignantService.getEtudiantsByModule(activeModuleId),
          enseignantService.getNotesByModule(activeModuleId)
        ]);

        const notesMap = new Map(notes.map(n => [n.etudiantId, n]));
        const merged = etudiants.map(e => {
          const existing = notesMap.get(e.id);
          return {
            etudiantId: e.id,
            matricule: e.matricule,
            nomComplet: `${e.prenom} ${e.nom}`,
            noteCc: existing ? existing.noteCc : '',
            noteExamen: existing ? existing.noteExamen : '',
            moyenneModule: existing ? existing.moyenneModule : null
          };
        });
        setRows(merged);
      } catch (err) {
        setError(err.response?.data?.message || 'Impossible de charger les étudiants ou les notes du module.');
      }
    };

    loadData();
  }, [moduleId]);

  const handleChange = (etudiantId, field, value) => {
    setRows(prev =>
      prev.map(r => (r.etudiantId === etudiantId ? { ...r, [field]: value } : r))
    );
  };

  const handleSave = async (row) => {
    setError('');
    setSuccess('');

    const cc = parseFloat(row.noteCc);
    const ex = parseFloat(row.noteExamen);

    if (Number.isNaN(cc) || Number.isNaN(ex) || cc < 0 || cc > 20 || ex < 0 || ex > 20) {
      setError(`Notes invalides pour ${row.nomComplet} : veuillez saisir des valeurs entre 0 et 20.`);
      return;
    }

    try {
      setSavingId(row.etudiantId);
      const targetModuleId = moduleInfo ? moduleInfo.moduleId : Number(moduleId);
      const saved = await enseignantService.saisirNote({
        etudiantId: row.etudiantId,
        moduleId: targetModuleId,
        noteCc: cc,
        noteExamen: ex
      });

      setRows(prev =>
        prev.map(r =>
          r.etudiantId === row.etudiantId
            ? { ...r, noteCc: saved.noteCc, noteExamen: saved.noteExamen, moyenneModule: saved.moyenneModule }
            : r
        )
      );
      setSuccess(`Note enregistrée pour ${row.nomComplet} (Moyenne : ${saved.moyenneModule}/20).`);
    } catch (err) {
      setError(err.response?.data?.message || `Erreur lors de l'enregistrement pour ${row.nomComplet}.`);
    } finally {
      setSavingId(null);
    }
  };

  return (
    <Container sx={{ mt: 4, mb: 4, bgcolor: '#ffffff', color: '#000000', p: 4, borderRadius: 2, boxShadow: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 2, mb: 3 }}>
        <Typography variant="h4">
          Saisie des Notes {moduleInfo ? `— ${moduleInfo.code} : ${moduleInfo.nom}` : ''}
        </Typography>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
          {modules.length > 0 && (
            <FormControl size="small" sx={{ minWidth: 260 }}>
              <InputLabel id="select-module-label">Module</InputLabel>
              <Select
                labelId="select-module-label"
                label="Module"
                value={moduleInfo ? String(moduleInfo.moduleId) : ''}
                onChange={(e) => navigate(`/enseignant/notes/${e.target.value}`)}
              >
                {modules.map((m) => (
                  <MenuItem key={m.moduleId} value={String(m.moduleId)}>
                    {m.code} — {m.nom}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          )}
          <Button variant="outlined" onClick={() => navigate('/enseignant/dashboard')}>
            Retour aux modules
          </Button>
        </Box>
      </Box>

      {modules.length === 0 && !error && (
        <Alert severity="info" sx={{ mb: 2 }}>
          Aucun module ne vous est encore affecté. Demandez à un administrateur de vous affecter un module pour pouvoir saisir les notes.
        </Alert>
      )}
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}

      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Matricule</TableCell>
            <TableCell>Étudiant</TableCell>
            <TableCell>Note CC (40%)</TableCell>
            <TableCell>Note Examen (60%)</TableCell>
            <TableCell>Moyenne</TableCell>
            <TableCell align="right">Action</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {rows.length === 0 ? (
            <TableRow>
              <TableCell colSpan={6} align="center">Aucun étudiant trouvé pour ce module.</TableCell>
            </TableRow>
          ) : (
            rows.map(row => {
              const cc = parseFloat(row.noteCc);
              const ex = parseFloat(row.noteExamen);
              const preview = !Number.isNaN(cc) && !Number.isNaN(ex)
                ? (cc * 0.4 + ex * 0.6).toFixed(2)
                : '-';

              return (
                <TableRow key={row.etudiantId}>
                  <TableCell><Chip label={row.matricule} size="small" /></TableCell>
                  <TableCell>{row.nomComplet}</TableCell>
                  <TableCell>
                    <TextField
                      type="number"
                      size="small"
                      value={row.noteCc}
                      onChange={e => handleChange(row.etudiantId, 'noteCc', e.target.value)}
                      inputProps={{ min: 0, max: 20, step: 0.25 }}
                      sx={{ width: 110 }}
                    />
                  </TableCell>
                  <TableCell>
                    <TextField
                      type="number"
                      size="small"
                      value={row.noteExamen}
                      onChange={e => handleChange(row.etudiantId, 'noteExamen', e.target.value)}
                      inputProps={{ min: 0, max: 20, step: 0.25 }}
                      sx={{ width: 110 }}
                    />
                  </TableCell>
                  <TableCell>
                    <strong>{row.moyenneModule !== null ? row.moyenneModule : preview}</strong> / 20
                  </TableCell>
                  <TableCell align="right">
                    <Button
                      variant="contained"
                      size="small"
                      disabled={savingId === row.etudiantId}
                      onClick={() => handleSave(row)}
                    >
                      {savingId === row.etudiantId ? 'Enregistrement...' : 'Enregistrer'}
                    </Button>
                  </TableCell>
                </TableRow>
              );
            })
          )}
        </TableBody>
      </Table>
    </Container>
  );
}