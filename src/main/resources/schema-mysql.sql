-- Lancé à chaque démarrage, après Hibernate. « ddl-auto=update » ajoute les colonnes mais n'enlève jamais NOT NULL.
-- Un message ou une notification de l'administration n'a pas de stage : la colonne doit accepter NULL.
-- Les données déjà enregistrées ne changent pas.
alter table message modify stage_id bigint null;
alter table notification modify stage_id bigint null;
