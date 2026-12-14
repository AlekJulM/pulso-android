import test from 'node:test';
import assert from 'node:assert/strict';
import {
  createInitialData,
  getMonth,
  monthStats,
  toggleCheck,
  daysInMonth,
  isScheduled,
  isChecked,
  streak,
  totalXP,
  validateData,
  formatNumber,
  computeDurationLabel,
  weeklyStudyGoalMinutes,
} from '../dist/model.js';

test('el calendario respeta meses cortos, años bisiestos y 31 días', () => {
  assert.equal(daysInMonth(2026, 1), 28);
  assert.equal(daysInMonth(2028, 1), 29);
  assert.equal(daysInMonth(2026, 9), 31);
  assert.equal(daysInMonth(2026, 10), 30);
});

test('las metas excluyen los fines de semana de los hábitos laborales', () => {
  const data = createInitialData(), stats = monthStats(data, 2026, 9);
  assert.equal(stats.habits.find(h => h.id === 'run').total, 22);
  assert.equal(stats.habits.find(h => h.id === 'steps').total, 31);
  assert.equal(isScheduled(data.habits.find(h => h.id === 'run'), 2026, 9, 18), false);
  assert.equal(stats.daily.length, 31);
  assert.equal(stats.done, 0);
  assert.equal(stats.total, 340);
});

test('marcar y desmarcar actualiza todos los cálculos sin duplicar checks', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.id === 'water');
  toggleCheck(h, rec, 2026, 9, 18);
  const stats = monthStats(data, 2026, 9);
  assert.equal(stats.done, 1);
  assert.equal(stats.daily[17].done, 1);
  assert.equal(stats.habits.find(h => h.id === 'water').percent, 100 / 31);
  assert.equal(stats.percent, 100 / 340);
  assert.equal(totalXP(data), 10);
  toggleCheck(h, rec, 2026, 9, 18);
  assert.deepEqual(rec.checks.water, []);
  assert.equal(monthStats(data, 2026, 9).done, 0);
  assert.equal(totalXP(data), 0);
});

test('no se pueden completar hábitos en días que son de descanso', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.id === 'run');
  toggleCheck(h, rec, 2026, 9, 18);
  assert.equal(monthStats(data, 2026, 9).done, 0);
  assert.equal(isChecked(h, rec, 18), false);
});

test('pasos y su checkbox se mantienen sincronizados en ambas direcciones y respetan meta personalizada', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.type === 'steps');
  rec.steps[18] = 9999;
  assert.equal(isChecked(h, rec, 18), false);
  rec.steps[18] = 12345;
  assert.equal(isChecked(h, rec, 18), true);
  assert.equal(monthStats(data, 2026, 9).done, 1);
  toggleCheck(h, rec, 2026, 9, 18);
  assert.equal(rec.steps[18], 0);
  toggleCheck(h, rec, 2026, 9, 18);
  assert.equal(rec.steps[18], 10000);

  // Meta personalizada (ej. 8.000 pasos)
  data.profile.stepGoal = 8000;
  rec.steps[19] = 8200;
  assert.equal(isChecked(h, rec, 19, 8000), true);
  assert.equal(monthStats(data, 2026, 9).done, 2);
});

test('el filtro semanal incluye únicamente los días del bloque y suma al total', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.id === 'water');
  [1, 8, 15, 22, 31].forEach(day => toggleCheck(h, rec, 2026, 9, day));
  const weeks = [1, 2, 3, 4, 5].map(week => monthStats(data, 2026, 9, week));
  assert.deepEqual(weeks.map(s => s.done), [1, 1, 1, 1, 1]);
  assert.equal(weeks.reduce((n, s) => n + s.total, 0), monthStats(data, 2026, 9).total);
  assert.deepEqual(weeks[4].daily.map(d => d.day), [29, 30, 31]);
});

test('los registros de cada mes y año permanecen separados', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.id === 'water');
  toggleCheck(h, rec, 2026, 9, 18);
  rec.notes = 'Una nota de octubre';
  rec.goals[0].done = true;
  const november = getMonth(data, 2026, 10);
  assert.equal(monthStats(data, 2026, 10).done, 0);
  assert.equal(monthStats(data, 2027, 9).done, 0);
  assert.equal(november.notes, '');
  assert.equal(november.goals[0].done, false);
  assert.equal(getMonth(data, 2026, 9).notes, 'Una nota de octubre');
});

test('el tiempo de estudio suma por semana y da XP independientemente de los checks', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9);
  rec.sessions = [
    { id: 's1', date: '2026-10-18', category: 'python', minutes: 90, learning: 'Tests' },
    { id: 's2', date: '2026-10-19', category: 'ingles', minutes: 45, learning: 'Listening' },
  ];
  assert.equal(monthStats(data, 2026, 9).minutes, 135);
  assert.equal(monthStats(data, 2026, 9, 3).minutes, 135);
  assert.equal(monthStats(data, 2026, 9, 2).minutes, 0);
  assert.equal(monthStats(data, 2026, 9).done, 0);
  assert.equal(totalXP(data), 45);
});

test('la racha cruza meses y admite que hoy todavía no haya registros', () => {
  const data = createInitialData(), h = data.habits.find(h => h.id === 'water');
  toggleCheck(h, getMonth(data, 2026, 8), 2026, 8, 30);
  toggleCheck(h, getMonth(data, 2026, 9), 2026, 9, 1);
  assert.equal(streak(data, '2026-10-01'), 2);
  assert.equal(streak(data, '2026-10-02'), 2);
  assert.equal(streak(data, '2026-10-03'), 0);
});

test('recalcular después de cambiar la frecuencia respeta los checks anteriores', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9), h = data.habits.find(h => h.id === 'water');
  toggleCheck(h, rec, 2026, 9, 18);
  h.days = [1, 2, 3, 4, 5];
  assert.equal(monthStats(data, 2026, 9).done, 0);
  h.days = [0, 1, 2, 3, 4, 5, 6];
  assert.equal(monthStats(data, 2026, 9).done, 1);
});

test('exportar e importar conserva hábitos, perfil, rutina, plan, pasos, sesiones, objetivos y notas', () => {
  const data = createInitialData(), rec = getMonth(data, 2026, 9);
  data.profile.userName = 'Sofía';
  data.profile.avatar = '🌸';
  data.profile.stepGoal = 8500;
  data.preferences.theme = 'rose';
  rec.steps[18] = 10001;
  rec.notes = 'Ideas con tildes y emojis 🧠';
  rec.goals[0].done = true;
  rec.sessions.push({ id: 's1', date: '2026-10-18', category: 'ia', minutes: 75, learning: 'RAG y evaluación' });
  assert.deepEqual(validateData(JSON.parse(JSON.stringify(data))), data);
});

test('migra respaldos antiguos v1 a v2 sin perder datos y limpia bandera 🇬🇧', () => {
  const base = createInitialData();
  const v1 = {
    version: 1,
    habits: base.habits.map(h => (h.id === 'english' ? { ...h, emoji: '🇬🇧' } : h)),
    months: {
      '2026-10': {
        checks: { water: [1, 2] },
        steps: { '1': 10200 },
        sessions: [],
        notes: 'Respaldo anterior',
        goals: [{ id: 'g1', text: 'Leer', done: true }],
      },
    },
    preferences: { year: 2026, month: 9 },
  };
  const migrated = validateData(v1);
  assert.equal(migrated.version, 2);
  assert.equal(migrated.preferences.theme, 'dark');
  assert.equal(migrated.profile.stepGoal, 10000);
  assert.equal(migrated.routine.length, 12);
  assert.equal(migrated.studyPlan.length, 5);
  assert.equal(migrated.habits.find(h => h.id === 'english').emoji, '🗣️');
  assert.equal(migrated.months['2026-10'].notes, 'Respaldo anterior');
});

test('la importación rechaza registros corruptos o claves que podrían romper el modelo', () => {
  const variants = [
    d => { d.habits[0].id = '__proto__'; },
    d => { d.habits[0].days = []; },
    d => { d.habits[0].days = [7]; },
    d => { d.habits[0].group = 'Otro'; },
    d => { d.habits[0].emoji = '   '; },
    d => { d.habits[0].type = 'steps'; },
    d => { d.habits[1].id = d.habits[0].id; },
    d => { getMonth(d, 2026, 9).steps[18] = -10; },
    d => { getMonth(d, 2026, 9).steps['05'] = 5000; },
    d => { getMonth(d, 2026, 1).checks.water = [31]; },
    d => { getMonth(d, 2026, 9).checks.inexistente = [1]; },
    d => { d.months['1999-12'] = getMonth(d, 2026, 9); },
    d => { getMonth(d, 2026, 9).sessions = [{ id: 's1', date: '2026-10-18', category: 'constructor', minutes: 30, learning: '' }]; },
    d => { d.preferences.month = 12; },
    d => { d.preferences.theme = 'neon'; },
    d => { d.profile.stepGoal = 100; },
    d => { d.routine[0].start = '25:99'; },
    d => { d.studyPlan = d.studyPlan.slice(0, 3); },
    d => { d.habits = Array.from({ length: 26 }, () => d.habits[0]); },
  ];
  for (const modify of variants) {
    const data = createInitialData();
    modify(data);
    assert.throws(() => validateData(data));
  }
});

test('formatNumber, computeDurationLabel y weeklyStudyGoalMinutes calculan correctamente', () => {
  assert.equal(formatNumber(2500), '2.500');
  assert.equal(formatNumber(10000), '10.000');
  assert.equal(computeDurationLabel('07:00', '07:30'), '30 min');
  assert.equal(computeDurationLabel('08:00', '13:00'), '5 h');
  assert.equal(computeDurationLabel('19:30', '21:00'), '1 h 30');
  assert.equal(computeDurationLabel('23:00', '07:00'), '8 h');
  assert.equal(weeklyStudyGoalMinutes(createInitialData().studyPlan), 825);
});
