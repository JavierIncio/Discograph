-- Datos de demostración para desarrollo. Borra los datos actuales y los reemplaza.
-- No es una migración Flyway: se ejecuta manualmente.
TRUNCATE TABLE
  collection_album, track_artist, album_genre, album_artist,
  release, track, collection, album, genre, label, artist
RESTART IDENTITY CASCADE;

DO $$
DECLARE
  v_pf bigint;
  v_dg bigint;
  v_rock bigint;
  v_prog bigint;
  v_art bigint;
  v_harvest bigint;
  v_dsotm bigint;
  v_wywh bigint;
  v_fav bigint;
BEGIN
  INSERT INTO artist (name, sort_name, artist_type, country_code)
    VALUES ('Pink Floyd', 'Pink Floyd', 'GROUP', 'GB') RETURNING id INTO v_pf;
  INSERT INTO artist (name, sort_name, artist_type, country_code)
    VALUES ('David Gilmour', 'Gilmour, David', 'PERSON', 'GB') RETURNING id INTO v_dg;

  INSERT INTO genre (name) VALUES ('Rock') RETURNING id INTO v_rock;
  INSERT INTO genre (name, parent_genre_id) VALUES ('Progressive Rock', v_rock) RETURNING id INTO v_prog;
  INSERT INTO genre (name, parent_genre_id) VALUES ('Art Rock', v_rock) RETURNING id INTO v_art;

  INSERT INTO label (name, country_code) VALUES ('Harvest', 'GB') RETURNING id INTO v_harvest;

  INSERT INTO album (title, release_type, original_release_date, description)
    VALUES ('The Dark Side of the Moon', 'ALBUM', '1973-03-01', 'Octavo album de estudio de Pink Floyd.')
    RETURNING id INTO v_dsotm;
  INSERT INTO album (title, release_type, original_release_date, description)
    VALUES ('Wish You Were Here', 'ALBUM', '1975-09-12', 'Noveno album de estudio de Pink Floyd.')
    RETURNING id INTO v_wywh;

  INSERT INTO album_artist (album_id, artist_id, role, display_order) VALUES
    (v_dsotm, v_pf, 'PRIMARY', 0),
    (v_wywh, v_pf, 'PRIMARY', 0);

  INSERT INTO album_genre (album_id, genre_id) VALUES
    (v_dsotm, v_prog), (v_dsotm, v_art),
    (v_wywh, v_prog);

  INSERT INTO track (album_id, title, track_number, disc_number, duration_seconds) VALUES
    (v_dsotm, 'Speak to Me / Breathe', 1, 1, 233),
    (v_dsotm, 'Time', 2, 1, 413),
    (v_dsotm, 'Money', 3, 1, 382),
    (v_wywh, 'Shine On You Crazy Diamond (Parts I-V)', 1, 1, 811),
    (v_wywh, 'Wish You Were Here', 2, 1, 334);

  INSERT INTO track_artist (track_id, artist_id, role, display_order)
  SELECT t.id, v_pf, 'PRIMARY', 0 FROM track t WHERE t.album_id IN (v_dsotm, v_wywh);

  INSERT INTO track_artist (track_id, artist_id, role, display_order)
  SELECT t.id, v_dg, 'FEATURED', 1 FROM track t WHERE t.album_id = v_dsotm AND t.track_number = 3;

  INSERT INTO release (album_id, release_date, country_code, format, edition_description, catalog_number, label_id, media_count)
  VALUES
    (v_dsotm, '1973-03-01', 'GB', 'VINYL', 'UK original pressing', 'SHVL 804', v_harvest, 1),
    (v_wywh, '1975-09-12', 'GB', 'CD', 'Remaster', 'CDP 7460352', v_harvest, 1);

  INSERT INTO collection (name, description) VALUES ('Favoritos', 'Discos imprescindibles.') RETURNING id INTO v_fav;
  INSERT INTO collection_album (collection_id, album_id, position, notes)
  VALUES (v_fav, v_dsotm, 0, 'Primera escucha obligatoria');
END $$;
