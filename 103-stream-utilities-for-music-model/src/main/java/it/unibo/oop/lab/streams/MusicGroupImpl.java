package it.unibo.oop.lab.streams;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.Collectors;

import java.util.stream.Stream;

/**
 * This class implements the MusicGroup interface, representing a music group with albums and songs.
 */
public final class MusicGroupImpl implements MusicGroup {

    private final Map<String, Integer> albums = new LinkedHashMap<>();
    private final Set<Song> songs = new LinkedHashSet<>();

    @Override
    public void addAlbum(final String albumName, final int year) {
        this.albums.put(albumName, year);
    }

    @Override
    public void addSong(final String songName, final Optional<String> albumName, final double duration) {
        if (albumName.isPresent() && !this.albums.containsKey(albumName.get())) {
            throw new IllegalArgumentException("invalid album name");
        }
        this.songs.add(new MusicGroupImpl.Song(songName, albumName, duration));
    }

    @Override
    public Stream<String> orderedSongNames() {
        return songs.stream().map(Song::getSongName).sorted();
    }

    @Override
    public Stream<String> albumNames() {
        return albums.keySet().stream();
    }

    @Override
    public Stream<String> albumInYear(final int year) {
        return albums.keySet().stream().filter(key -> albums.get(key) == year);
    }

    @Override
    public int countSongs(final String albumName) {
        return songs.stream()
        .filter(song -> song.getAlbumName().isPresent() && song.getAlbumName().get().equals(albumName))
        .mapToInt(e -> Integer.valueOf(1))
        .sum();
    }

    @Override
    public int countSongsInNoAlbum() {
        return songs.stream().filter(song -> song.getAlbumName().isEmpty())
        .mapToInt(e -> Integer.valueOf(1))
        .sum();
    }

    @Override
    public OptionalDouble averageDurationOfSongs(final String albumName) {
        return songs.stream()
        .filter(song -> song.getAlbumName().isPresent() && song.getAlbumName().get().equals(albumName))
        .mapToDouble(e -> e.getDuration())
        .average();
    }

    @Override
    public Optional<String> longestSong() {
        return Optional.of(
            songs.stream()
            .max((s1,s2) -> Double.compare(s1.getDuration(), s2.getDuration()))
            .get()
            .getSongName());
    }

    @Override
    public Optional<String> longestAlbum() {
        return songs.stream()
        .filter(song -> song.getAlbumName().isPresent())
        .collect(Collectors.groupingBy(
            Song::getAlbumName,
            HashMap::new,
            Collectors.summingDouble(Song::getDuration)))
        .entrySet()
        .stream()
        .max((a1,a2) -> Double.compare(a1.getValue(), a2.getValue()))
        .get()
        .getKey();
    }

    private static final class Song {

        private final String songName;
        private final Optional<String> albumName;
        private final double duration;
        private int hash;

        Song(final String name, final Optional<String> album, final double len) {
            super();
            this.songName = name;
            this.albumName = album;
            this.duration = len;
        }

        String getSongName() {
            return songName;
        }

        Optional<String> getAlbumName() {
            return albumName;
        }

        double getDuration() {
            return duration;
        }

        @Override
        public int hashCode() {
            if (hash == 0) {
                hash = Objects.hash(songName, albumName, duration);
            }
            return hash;
        }

        @Override
        public boolean equals(final Object obj) {
            return obj instanceof Song other
                && albumName.equals(other.albumName)
                && songName.equals(other.songName)
                && duration == other.duration;
        }

        @Override
        public String toString() {
            return "Song [songName=" + songName + ", albumName=" + albumName + ", duration=" + duration + "]";
        }
    }

}
