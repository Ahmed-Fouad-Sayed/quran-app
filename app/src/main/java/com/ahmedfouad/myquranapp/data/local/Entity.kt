package com.ahmedfouad.myquranapp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Chapter table (formerly Surah)
 */
@Entity(
    tableName = "chapters",
    indices = [Index(value = ["chapter_number"], unique = true)]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = false) @ColumnInfo(name = "chapter_id") val chapterId: Long,
    @ColumnInfo(name = "surah_name") val surahName: String,
    @ColumnInfo(name = "revelation_type") val revelationType: String,
    @ColumnInfo(name = "chapter_number") val chapterNumber: Int? = null,
    @ColumnInfo(name = "created_at") val createdAt: String? = null // Use String for TIMESTAMP
)

/**
 * Room entity for Verse table
 */
@Entity(
    tableName = "verses",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["chapter_id"],
            childColumns = ["chapter_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["chapter_id"]),
        Index(value = ["verse_hash"], unique = true),
        Index(value = ["chapter_id", "verse_hash"], unique = true)
    ]
)
data class VerseEntity(
    @PrimaryKey(autoGenerate = false) @ColumnInfo(name = "verse_id") val verseId: Long,
    @ColumnInfo(name = "chapter_id") val chapterId: Long,
    @ColumnInfo(name = "verse_text") val verseText: String,
    @ColumnInfo(name = "verse_hash") val verseHash: String,
    @ColumnInfo(name = "created_at") val createdAt: String? = null // Use String for TIMESTAMP
)

/**
 * Room entity for TafsirBook table (formerly TafsirSource)
 */
@Entity(
    tableName = "tafsir_book",
    indices = [Index(value = ["book_hash"], unique = true)]
)
data class TafsirBookEntity(
    @PrimaryKey(autoGenerate = false) @ColumnInfo(name = "tafsir_book_id") val tafsirBookId: Long,
    @ColumnInfo(name = "book_title") val bookTitle: String,
    @ColumnInfo(name = "author_name") val authorName: String? = null,
    @ColumnInfo(name = "book_description") val bookDescription: String? = null,
    @ColumnInfo(name = "book_hash") val bookHash: String,
    @ColumnInfo(name = "created_at") val createdAt: String? = null // Use String for TIMESTAMP
)

/**
 * Room entity for TafsirText table (formerly Tafsir)
 */
@Entity(
    tableName = "tafsir_text",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["chapter_id"],
            childColumns = ["chapter_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["verse_id"],
            childColumns = ["verse_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TafsirBookEntity::class,
            parentColumns = ["tafsir_book_id"],
            childColumns = ["tafsir_book_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["chapter_id"]),
        Index(value = ["verse_id"]),
        Index(value = ["tafsir_book_id"]),
        Index(value = ["verse_id", "tafsir_book_id"], unique = true)
    ]
)
data class TafsirTextEntity(
    @PrimaryKey(autoGenerate = false) @ColumnInfo(name = "tafsir_text_id") val tafsirTextId: Long,
    @ColumnInfo(name = "chapter_id") val chapterId: Long,
    @ColumnInfo(name = "verse_id") val verseId: Long,
    @ColumnInfo(name = "tafsir_book_id") val tafsirBookId: Long,
    @ColumnInfo(name = "tafsir_text") val tafsirText: String,
    @ColumnInfo(name = "summary") val summary: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String? = null // Use String for TIMESTAMP
)

/**
 * Room entity for Bookmark table
 * Note: This table is created separately for user data, not part of the pre-populated database
 */
@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["verse_id"],
            childColumns = ["verse_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TafsirTextEntity::class,
            parentColumns = ["tafsir_text_id"],
            childColumns = ["tafsir_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["verse_id"]),
        Index(value = ["tafsir_id"])
    ]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "verse_id") val verseId: Long? = null,
    @ColumnInfo(name = "tafsir_id") val tafsirId: Long? = null,
    @ColumnInfo(name = "bookmark_type") val bookmarkType: String,
    @ColumnInfo(name = "notes") val notes: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String? = null
)

/**
 * Room entity for Highlight table
 * Note: This table is created separately for user data, not part of the pre-populated database
 */
@Entity(
    tableName = "highlights",
    foreignKeys = [
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["verse_id"],
            childColumns = ["verse_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TafsirTextEntity::class,
            parentColumns = ["tafsir_text_id"],
            childColumns = ["tafsir_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["verse_id"]),
        Index(value = ["tafsir_id"])
    ]
)
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "verse_id") val verseId: Long? = null,
    @ColumnInfo(name = "tafsir_id") val tafsirId: Long? = null,
    @ColumnInfo(name = "highlight_type") val highlightType: String,
    @ColumnInfo(name = "start_position") val startPosition: Int? = null,
    @ColumnInfo(name = "end_position") val endPosition: Int? = null,
    @ColumnInfo(name = "color") val color: String = "#D4AF37",
    @ColumnInfo(name = "created_at") val createdAt: String? = null
)
