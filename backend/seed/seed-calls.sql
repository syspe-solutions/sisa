-- Dev seed: pacientes aguardando chamada (hoje), alguns já triados com cores variadas.
-- Reexecutável: remove antes os dados de seed (CPF 999.000.000-xx) e recria.
-- Uso: docker exec -i sisa-db psql -U sisa -d sisa < backend/seed/seed-calls.sql

DELETE FROM triages WHERE visit_id IN (
    SELECT v.id FROM visits v JOIN patients p ON p.id = v.patient_id WHERE p.cpf LIKE '999.000.000-%');
DELETE FROM visits WHERE patient_id IN (SELECT id FROM patients WHERE cpf LIKE '999.000.000-%');
DELETE FROM patients WHERE cpf LIKE '999.000.000-%';

CREATE TEMP TABLE seed (n int, name text, age int, sex text, svc text, code text, mins_ago int, color text, flow text, complaint text);
INSERT INTO seed VALUES
 (1,'Maria das Dores Silva',67,'feminino','CG','201',55,'YELLOW','Mal-estar em Adultos','Tontura e fraqueza há 2 dias'),
 (2,'João Pedro Almeida',34,'masculino','CG','202',50,'GREEN','Dor Lombar','Dor lombar após esforço'),
 (3,'Ana Beatriz Costa',29,'feminino','CG','203',46,NULL,NULL,NULL),
 (4,'Carlos Eduardo Souza',58,'masculino','CG','204',42,'RED','Dor Torácica','Dor no peito irradiando para o braço'),
 (5,'Fernanda Lima',41,'feminino','CG','205',38,'ORANGE','Dor Abdominal','Dor abdominal intensa'),
 (6,'Roberto Nascimento',72,'masculino','CG','206',33,'BLUE','Feridas','Curativo de rotina'),
 (7,'Juliana Ribeiro',23,'feminino','CG','207',27,NULL,NULL,NULL),
 (8,'Paulo Henrique Martins',45,'masculino','CG','208',22,'YELLOW','Cefaleia','Cefaleia persistente'),
 (9,'Luciana Ferreira',36,'feminino','ORT','301',44,'YELLOW','Quedas','Queda de escada, dor no tornozelo'),
 (10,'Marcos Vinícius Rocha',19,'masculino','ORT','302',35,'GREEN','Dor em Membros','Dor no joelho após futebol'),
 (11,'Teresa Cristina Gomes',81,'feminino','ORT','303',28,'ORANGE','Quedas','Queda, suspeita de fratura de quadril'),
 (12,'Antônio Carvalho',63,'masculino','PREF','401',30,NULL,NULL,NULL),
 (13,'Helena Duarte',77,'feminino','PREF','402',18,'YELLOW','Mal-estar em Adultos','Falta de ar leve'),
 (14,'George Uamirim',38,'masculino','CG','209',15,'YELLOW','Dor Abdominal','Dor abdominal há 1 dia'),
 (15,'Isabela Pereira',31,'feminino','CG','210',12,'GREEN','Cefaleia','Cefaleia leve recorrente');

INSERT INTO patients (id, cpf, patient_name, age, sex)
SELECT gen_random_uuid(), format('999.000.000-%s', lpad(n::text, 2, '0')), name, age, sex FROM seed;

INSERT INTO visits (id, patient_id, service_type_id, call_code, arrived_at, status)
SELECT gen_random_uuid(), p.id, st.id, s.code, (now() at time zone 'America/Sao_Paulo') - make_interval(mins => s.mins_ago), 'WAITING'
FROM seed s
JOIN patients p ON p.cpf = format('999.000.000-%s', lpad(s.n::text, 2, '0'))
JOIN service_types st ON st.code = s.svc
WHERE NOT EXISTS (SELECT 1 FROM visits v WHERE v.call_code = s.code AND date(v.arrived_at) = (now() at time zone 'America/Sao_Paulo')::date);

INSERT INTO triages (id, visit_id, chief_complaint, risk_color, flowchart, practitioner_name, practitioner_license_number, classified_at)
SELECT gen_random_uuid(), v.id, s.complaint, s.color, s.flow, 'Enf. Camila Torres', 'COREN-SP 123456', (now() at time zone 'America/Sao_Paulo')
FROM seed s JOIN visits v ON v.call_code = s.code AND date(v.arrived_at) = (now() at time zone 'America/Sao_Paulo')::date
WHERE s.color IS NOT NULL;

SELECT st.code, v.call_code, p.patient_name, v.status, t.risk_color
FROM visits v JOIN patients p ON p.id=v.patient_id JOIN service_types st ON st.id=v.service_type_id
LEFT JOIN triages t ON t.visit_id=v.id WHERE date(v.arrived_at)=(now() at time zone 'America/Sao_Paulo')::date ORDER BY st.code, v.arrived_at;
