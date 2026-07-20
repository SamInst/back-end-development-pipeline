-- Sample data for visually reviewing the board (project ISTOEP).
-- Assumes the dev seed ran once: usuario 1, projeto 1, etapa 1..4, modulo 1..3.
-- Adjust ids if yours differ (SELECT id, nome FROM etapa; SELECT id, nome FROM modulo;).

-- A few labels
INSERT INTO etiqueta (projeto_id, nome, cor) VALUES
  (1, 'frontend', '#0EA5E9'),
  (1, 'urgente',  '#8B5CF6'),
  (1, 'bug',      '#EF4444')
ON CONFLICT (projeto_id, nome) DO NOTHING;

-- Tasks across stages/modules: overdue, blocked, assigned, with checklist + tags.
INSERT INTO tarefa (modulo_id, etapa_id, codigo, titulo, prioridade, ordem, autor_id, designado_id, fim_previsto, bloqueada, motivo_bloqueio) VALUES
  (2, 1, 'ISTOEP-1', 'Fechamento financeiro mensal',            'ALTA',    0, 1, 1, now() - interval '2 days', false, NULL),
  (2, 1, 'ISTOEP-2', 'Conciliação de cartões',                  'MEDIA',   1, 1, NULL, now() + interval '5 days', false, NULL),
  (3, 1, 'ISTOEP-3', 'Regras de disponibilidade de quartos',    'CRITICA', 2, 1, 1, NULL, true, 'Aguardando definição do produto'),
  (1, 2, 'ISTOEP-4', 'Formulário de cadastro de hóspede',       'MEDIA',   0, 1, 1, now() + interval '1 day', false, NULL),
  (3, 2, 'ISTOEP-5', 'Calendário de reservas',                  'ALTA',    1, 1, NULL, now() - interval '1 day', false, NULL),
  (2, 4, 'ISTOEP-6', 'Exportação de notas fiscais',             'BAIXA',   0, 1, 1, now() - interval '10 days', false, NULL)
ON CONFLICT (codigo) DO NOTHING;

-- Checklist on ISTOEP-4 (shows 1/3)
INSERT INTO checklist_item (tarefa_id, descricao, concluido, ordem)
SELECT t.id, v.descricao, v.concluido, v.ordem
FROM tarefa t
CROSS JOIN (VALUES ('Layout', true, 0), ('Validação', false, 1), ('Integração', false, 2)) AS v(descricao, concluido, ordem)
WHERE t.codigo = 'ISTOEP-4';

-- Tags: frontend+urgente on ISTOEP-4, bug on ISTOEP-5
INSERT INTO tarefa_etiqueta (tarefa_id, etiqueta_id)
SELECT t.id, e.id FROM tarefa t, etiqueta e
WHERE t.codigo = 'ISTOEP-4' AND e.projeto_id = 1 AND e.nome IN ('frontend', 'urgente')
ON CONFLICT DO NOTHING;

INSERT INTO tarefa_etiqueta (tarefa_id, etiqueta_id)
SELECT t.id, e.id FROM tarefa t, etiqueta e
WHERE t.codigo = 'ISTOEP-5' AND e.projeto_id = 1 AND e.nome = 'bug'
ON CONFLICT DO NOTHING;
