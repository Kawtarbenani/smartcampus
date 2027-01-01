import { useEffect, useState } from 'react';
import {
  Container, Typography, Box, TextField, Button,
  MenuItem, Table, TableBody, TableCell, TableHead, TableRow, Alert
} from '@mui/material';
import { planificationService } from '../services/planificationService';
import { formationService } from '../services/formationService';
import { enseignantService } from '../services/enseignantService';

export default function Planification() {
  const [modules, setModules] = useState([]);
  const [enseignants, setEnseignants] = useState([]);
  const [salles, setSalles] = useState([]);
  const [seances, setSeances] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [form, setForm] = useState({
    dateSeance: '',
    heureDebut: '',
    heureFin: '',
    groupe: '',
    moduleId: '',
    enseignantId: '',
    salleId: '',
  });

  const loadAll = async () => {
    try {
      const [mods, profs, sals, seancs] = await Promise.all([
        formationService.getModules(),
        enseignantService.getAll(),
        planificationService.getSalles(),
        planificationService.getSeances(),
      ]);
      setModules(mods);
      setEnseignants(profs);
      setSalles(sals);
      setSeances(seancs);
    } catch {
      setError('Erreur lors du chargement des données (vérifiez votre connexion Admin).');
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (form.heureDebut >= form.heureFin) {
      setError("L'heure de début doit être strictement antérieure à l'heure de fin.");
      return;
    }

    try {
      await planificationService.createSeance({
        ...form,
        moduleId: Number(form.moduleId),
        enseignantId: Number(form.enseignantId),
        salleId: Number(form.salleId),
      });
      setSuccess('Séance planifiée avec succès !');
      setForm({
        dateSeance: '',
        heureDebut: '',
        heureFin: '',
        groupe: '',
        moduleId: '',
        enseignantId: '',
        salleId: '',
      });
      loadAll();
    } catch (err) {
      setError(
        err.response?.data?.message || 'Impossible de créer la séance (conflit ou données invalides).'
      );
    }
  };

  return (
    <Container sx={{ mt: 4, mb: 4, bgcolor: '#ffffff', color: '#000000', p: 4, borderRadius: 2, boxShadow: 3 }}>
      <Typography variant="h4" gutterBottom>Planification des Séances de Cours</Typography>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}

      <Box component="form" onSubmit={handleSubmit} sx={{ display: 'flex', flexWrap: 'wrap', gap: 2, mb: 4 }}>
        <TextField
          label="Date de la séance"
          type="date"
          required
          slotProps={{ inputLabel: { shrink: true } }}
          sx={{ minWidth: 170 }}
          value={form.dateSeance}
          onChange={(e) => setForm({ ...form, dateSeance: e.target.value })}
        />
        <TextField
          label="Heure début"
          type="time"
          required
          slotProps={{ inputLabel: { shrink: true } }}
          sx={{ minWidth: 140 }}
          value={form.heureDebut}
          onChange={(e) => setForm({ ...form, heureDebut: e.target.value })}
        />
        <TextField
          label="Heure fin"
          type="time"
          required
          slotProps={{ inputLabel: { shrink: true } }}
          sx={{ minWidth: 140 }}
          value={form.heureFin}
          onChange={(e) => setForm({ ...form, heureFin: e.target.value })}
        />
        <TextField
          label="Groupe"
          placeholder="ex: G1"
          required
          value={form.groupe}
          onChange={(e) => setForm({ ...form, groupe: e.target.value })}
        />
        <TextField
          select
          label="Module"
          required
          sx={{ minWidth: 220 }}
          value={form.moduleId}
          onChange={(e) => setForm({ ...form, moduleId: e.target.value })}
        >
          {modules.map((m) => (
            <MenuItem key={m.id} value={m.id}>{m.code} - {m.nom}</MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="Enseignant"
          required
          sx={{ minWidth: 220 }}
          value={form.enseignantId}
          onChange={(e) => setForm({ ...form, enseignantId: e.target.value })}
        >
          {enseignants.map((p) => (
            <MenuItem key={p.id} value={p.id}>{p.prenom} {p.nom}</MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="Salle"
          required
          sx={{ minWidth: 220 }}
          value={form.salleId}
          onChange={(e) => setForm({ ...form, salleId: e.target.value })}
        >
          {salles.map((s) => (
            <MenuItem key={s.id} value={s.id}>{s.code} - {s.nom} ({s.capacite} pl.)</MenuItem>
          ))}
        </TextField>

        <Button type="submit" variant="contained">Créer la séance</Button>
      </Box>

      <Typography variant="h6" gutterBottom>Séances planifiées</Typography>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Date</TableCell>
            <TableCell>Créneau</TableCell>
            <TableCell>Groupe</TableCell>
            <TableCell>Module</TableCell>
            <TableCell>Enseignant</TableCell>
            <TableCell>Salle</TableCell>
            <TableCell>Action</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {seances.map((s) => (
            <TableRow key={s.id}>
              <TableCell>{s.dateSeance}</TableCell>
              <TableCell>{s.heureDebut} - {s.heureFin}</TableCell>
              <TableCell>{s.groupe}</TableCell>
              <TableCell>{s.moduleCode} - {s.moduleNom}</TableCell>
              <TableCell>{s.enseignantNomComplet}</TableCell>
              <TableCell>{s.salleCode} ({s.salleNom})</TableCell>
              <TableCell>
                <Button color="error" onClick={() => planificationService.deleteSeance(s.id).then(loadAll)}>
                  Supprimer
                </Button>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </Container>
  );
}