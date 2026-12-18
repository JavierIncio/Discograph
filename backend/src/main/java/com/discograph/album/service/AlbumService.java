package com.discograph.album.service;

import com.discograph.album.dto.AlbumArtistRequest;
import com.discograph.album.dto.AlbumArtistResponse;
import com.discograph.album.dto.AlbumDetail;
import com.discograph.album.dto.AlbumRequest;
import com.discograph.album.dto.AlbumSummary;
import com.discograph.album.dto.GenreRef;
import com.discograph.album.dto.TrackArtistRequest;
import com.discograph.album.dto.TrackArtistResponse;
import com.discograph.album.dto.TrackRequest;
import com.discograph.album.dto.TrackResponse;
import com.discograph.album.model.Album;
import com.discograph.album.model.AlbumArtist;
import com.discograph.artist.model.ArtistRole;
import com.discograph.album.model.ReleaseType;
import com.discograph.album.model.Track;
import com.discograph.album.model.TrackArtist;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.artist.model.Artist;
import com.discograph.artist.repository.ArtistRepository;
import com.discograph.collection.model.CollectionAlbum;
import com.discograph.genre.model.Genre;
import com.discograph.genre.repository.GenreRepository;
import com.discograph.release.model.Release;
import com.discograph.release.model.ReleaseFormat;
import com.discograph.shared.exception.BadRequestException;
import com.discograph.shared.exception.ResourceNotFoundException;
import com.discograph.shared.web.PageRequests;
import com.discograph.shared.web.PageResponse;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AlbumService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("title", "originalReleaseDate", "createdAt", "updatedAt");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("title"));

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;

    public AlbumService(AlbumRepository albumRepository, ArtistRepository artistRepository,
                        GenreRepository genreRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AlbumSummary> findAll(String search, Long artistId, Long genreId,
                                              ReleaseType releaseType, Integer yearFrom, Integer yearTo,
                                              ReleaseFormat format, Long labelId, Long collectionId,
                                              Pageable pageable) {
        if (yearFrom != null && yearTo != null && yearFrom > yearTo) {
            throw new BadRequestException("'yearFrom' must be less than or equal to 'yearTo'");
        }
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        Page<Album> result = albumRepository.findAll(
            filter(search, artistId, genreId, releaseType, yearFrom, yearTo, format, labelId, collectionId),
            validated);
        return PageResponse.from(result, this::toSummary);
    }

    @Transactional(readOnly = true)
    public PageResponse<AlbumSummary> findByArtistId(Long artistId, Pageable pageable) {
        artistRepository.findById(artistId)
            .orElseThrow(() -> new ResourceNotFoundException("Artist not found: " + artistId));
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS,
            Sort.by(Sort.Order.asc("originalReleaseDate")));
        Page<Album> result = albumRepository.findAll(
            filter(null, artistId, null, null, null, null, null, null, null), validated);
        return PageResponse.from(result, this::toSummary);
    }

    @Transactional(readOnly = true)
    public AlbumDetail findById(Long id) {
        return toDetail(findEntity(id));
    }

    @Transactional
    public AlbumDetail create(AlbumRequest request) {
        Album album = new Album(request.title());
        apply(album, request);
        return toDetail(albumRepository.save(album));
    }

    @Transactional
    public AlbumDetail update(Long id, AlbumRequest request) {
        Album album = findEntity(id);
        apply(album, request);
        return toDetail(album);
    }

    @Transactional
    public void delete(Long id) {
        Album album = findEntity(id);
        albumRepository.delete(album);
    }

    private Album findEntity(Long id) {
        return albumRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Album not found: " + id));
    }

    private void apply(Album album, AlbumRequest request) {
        album.setTitle(request.title().trim());
        album.setReleaseType(request.releaseType() == null ? ReleaseType.ALBUM : request.releaseType());
        album.setOriginalReleaseDate(request.originalReleaseDate());
        album.setDescription(request.description());
        album.setCoverImageUrl(request.coverImageUrl());

        replaceArtists(album, request.artists());
        replaceGenres(album, request.genreIds());
        replaceTracks(album, request.tracks());
    }

    private void replaceArtists(Album album, List<AlbumArtistRequest> requests) {
        album.getArtists().clear();
        albumRepository.flush();
        for (AlbumArtistRequest request : safeList(requests)) {
            Artist artist = artistRepository.findById(request.artistId())
                .orElseThrow(() -> new BadRequestException("Artist not found: " + request.artistId()));
            album.addArtist(artist,
                request.role() == null ? ArtistRole.PRIMARY : request.role(),
                request.displayOrder() == null ? 0 : request.displayOrder());
        }
    }

    private void replaceGenres(Album album, List<Long> genreIds) {
        album.getGenres().clear();
        albumRepository.flush();
        List<Long> ids = safeList(genreIds);
        if (ids.isEmpty()) {
            return;
        }
        LinkedHashSet<Long> unique = new LinkedHashSet<>(ids);
        if (unique.size() != ids.size()) {
            throw new BadRequestException("genreIds must not contain duplicates");
        }
        Map<Long, Genre> genresById = loadGenresById(unique);
        for (Long id : unique) {
            album.addGenre(genresById.get(id));
        }
    }

    private void replaceTracks(Album album, List<TrackRequest> requests) {
        Map<Long, Track> existing = new LinkedHashMap<>();
        for (Track track : album.getTracks()) {
            if (track.getId() != null)
                existing.put(track.getId(), track);
        }

        Set<Long> seenIds = new HashSet<>();
        Set<String> seenPositions = new HashSet<>();
        List<Track> nextTracks = new ArrayList<>();

        for (TrackRequest request : safeList(requests)) {
            String position = request.discNumber() + ":" + request.trackNumber();
            if (!seenPositions.add(position)) {
                throw new BadRequestException("Duplicate track position: disc " + request.discNumber()
                    + ", track " + request.trackNumber());
            }

            Track track;
            if (request.id() == null) {
                track = new Track(request.title().trim(), request.trackNumber(), request.discNumber());
            } else {
                track = existing.get(request.id());
                if (track == null || !seenIds.add(request.id()))
                    throw new BadRequestException("Track not found in album: " + request.id());
                track.setTitle(request.title().trim());
                track.setTrackNumber(request.trackNumber());
                track.setDiscNumber(request.discNumber());
            }

            track.setDurationSeconds(request.durationSeconds());
            track.setIsrc(trimToNull(request.isrc()));
            track.getArtists().clear();
            albumRepository.flush();
            for (TrackArtistRequest artistRequest : safeList(request.artists())) {
                Artist artist = artistRepository.findById(artistRequest.artistId())
                    .orElseThrow(() -> new BadRequestException("Artist not found: " + artistRequest.artistId()));
                track.addArtist(artist,
                    artistRequest.role() == null ? ArtistRole.PRIMARY : artistRequest.role(),
                    artistRequest.displayOrder() == null ? 0 : artistRequest.displayOrder());
            }

            nextTracks.add(track);
        }

        album.getTracks().clear();
        for (Track track : nextTracks) {
            album.addTrack(track);
        }
    }

    private Map<Long, Genre> loadGenresById(Set<Long> ids) {
        List<Genre> found = genreRepository.findAllById(ids);
        Map<Long, Genre> byId = new LinkedHashMap<>();
        for (Genre genre : found) {
            byId.put(genre.getId(), genre);
        }
        for (Long id : ids) {
            if (!byId.containsKey(id)) {
                throw new BadRequestException("Genre not found: " + id);
            }
        }
        return byId;
    }

    private Specification<Album> filter(String search, Long artistId, Long genreId,
                                        ReleaseType releaseType, Integer yearFrom, Integer yearTo,
                                        ReleaseFormat format, Long labelId, Long collectionId) {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                Join<Album, AlbumArtist> albumArtist = root.join("artists", JoinType.LEFT);
                Join<AlbumArtist, Artist> artist = albumArtist.join("artist", JoinType.LEFT);
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(artist.get("name")), pattern)));
            }
            if (artistId != null) {
                Join<Album, AlbumArtist> filterArtist = root.join("artists", JoinType.INNER);
                predicates.add(cb.equal(filterArtist.get("artist").get("id"), artistId));
            }
            if (genreId != null) {
                Join<Album, Genre> genre = root.join("genres", JoinType.INNER);
                predicates.add(cb.equal(genre.get("id"), genreId));
            }
            if (releaseType != null) {
                predicates.add(cb.equal(root.get("releaseType"), releaseType));
            }
            if (yearFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                    cb.function("date_part", Double.class, cb.literal("year"), root.get("originalReleaseDate")),
                    yearFrom.doubleValue()));
            }
            if (yearTo != null) {
                predicates.add(cb.lessThanOrEqualTo(
                    cb.function("date_part", Double.class, cb.literal("year"), root.get("originalReleaseDate")),
                    yearTo.doubleValue()));
            }
            if (format != null || labelId != null) {
                Subquery<Long> releaseSub = query.subquery(Long.class);
                Root<Release> release = releaseSub.from(Release.class);
                List<Predicate> releasePredicates = new ArrayList<>();
                releasePredicates.add(cb.equal(release.get("album").get("id"), root.get("id")));
                if (format != null) {
                    releasePredicates.add(cb.equal(release.get("format"), format));
                }
                if (labelId != null) {
                    releasePredicates.add(cb.equal(release.get("label").get("id"), labelId));
                }
                releaseSub.select(release.get("id"))
                    .where(releasePredicates.toArray(new Predicate[0]));
                predicates.add(cb.exists(releaseSub));
            }
            if (collectionId != null) {
                Subquery<Long> collectionSub = query.subquery(Long.class);
                Root<CollectionAlbum> collectionAlbum = collectionSub.from(CollectionAlbum.class);
                collectionSub.select(collectionAlbum.get("id").get("albumId"))
                    .where(
                        cb.equal(collectionAlbum.get("id").get("albumId"), root.get("id")),
                        cb.equal(collectionAlbum.get("id").get("collectionId"), collectionId)
                    );
                predicates.add(cb.exists(collectionSub));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private AlbumSummary toSummary(Album album) {
        return new AlbumSummary(
            album.getId(), album.getTitle(), album.getReleaseType(), album.getOriginalReleaseDate(),
            album.getCoverImageUrl(),
            album.getArtists().stream().map(this::toArtistResponse).toList(),
            album.getGenres().stream().map(this::toGenreRef).toList());
    }

    private AlbumDetail toDetail(Album album) {
        return new AlbumDetail(
            album.getId(), album.getTitle(), album.getReleaseType(), album.getOriginalReleaseDate(),
            album.getDescription(), album.getCoverImageUrl(),
            album.getArtists().stream().map(this::toArtistResponse).toList(),
            album.getGenres().stream().map(this::toGenreRef).toList(),
            album.getTracks().stream().map(this::toTrackResponse).toList(),
            album.getCreatedAt(), album.getUpdatedAt());
    }

    private AlbumArtistResponse toArtistResponse(AlbumArtist credit) {
        return new AlbumArtistResponse(
            credit.getArtist().getId(), credit.getArtist().getName(),
            credit.getRole(), credit.getDisplayOrder());
    }

    private TrackResponse toTrackResponse(Track track) {
        return new TrackResponse(
            track.getId(), track.getTitle(), track.getTrackNumber(), track.getDiscNumber(),
            track.getDurationSeconds(), track.getIsrc(),
            track.getArtists().stream().map(this::toTrackArtistResponse).toList());
    }

    private TrackArtistResponse toTrackArtistResponse(TrackArtist credit) {
        return new TrackArtistResponse(
            credit.getArtist().getId(), credit.getArtist().getName(),
            credit.getRole(), credit.getDisplayOrder());
    }

    private GenreRef toGenreRef(Genre genre) {
        return new GenreRef(genre.getId(), genre.getName());
    }

    private static <T> List<T> safeList(List<T> values) {
        return values == null ? List.of() : values;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
