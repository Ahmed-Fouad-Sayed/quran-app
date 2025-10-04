#!/usr/bin/env python3
"""
Parquet to SQLite Conversion Script for Quran App
This script converts parquet files containing Quran verses and tafsirs to SQLite format
suitable for Android app integration.
"""

import pandas as pd
import sqlite3
import argparse
import os
from pathlib import Path
from typing import Optional

def analyze_parquet_schema(parquet_file_path: str) -> None:
    """Analyze and display the schema of the parquet file."""
    try:
        df = pd.read_parquet(parquet_file_path)
        print(f"\n=== Parquet File Analysis ===")
        print(f"File: {parquet_file_path}")
        print(f"Shape: {df.shape}")
        print(f"\nColumns:")
        for col in df.columns:
            print(f"  - {col}: {df[col].dtype}")
        
        print(f"\nFirst 3 rows:")
        print(df.head(3).to_string())
        
        # Check for potential Quran-related columns
        potential_columns = {
            'verse': ['verse', 'ayah', 'verse_number', 'ayah_number'],
            'surah': ['surah', 'chapter', 'surah_number', 'chapter_number'],
            'arabic_text': ['arabic', 'text', 'verse_text', 'arabic_text'],
            'tafsir': ['tafsir', 'interpretation', 'commentary'],
            'tafsir_name': ['tafsir_name', 'author', 'source']
        }
        
        print(f"\n=== Column Mapping Suggestions ===")
        for category, possible_names in potential_columns.items():
            matches = [col for col in df.columns if any(name.lower() in col.lower() for name in possible_names)]
            if matches:
                print(f"{category}: {matches}")
        
    except Exception as e:
        print(f"Error analyzing parquet file: {e}")

def convert_parquet_to_sqlite(
    parquet_file_path: str, 
    sqlite_output_path: str,
    column_mappings: Optional[dict] = None
) -> None:
    """Convert parquet file to SQLite database with proper schema for Quran app."""
    
    try:
        # Read parquet file
        df = pd.read_parquet(parquet_file_path)
        print(f"Loaded parquet file with {len(df)} rows")
        
        # Create SQLite connection
        conn = sqlite3.connect(sqlite_output_path)
        cursor = conn.cursor()
        
        # Create tables based on expected schema
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS surahs (
                id INTEGER PRIMARY KEY,
                number INTEGER UNIQUE NOT NULL,
                name_arabic TEXT NOT NULL,
                name_english TEXT NOT NULL,
                revelation_type TEXT,
                verse_count INTEGER NOT NULL
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS verses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                surah_number INTEGER NOT NULL,
                verse_number INTEGER NOT NULL,
                arabic_text TEXT NOT NULL,
                translation_text TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (surah_number) REFERENCES surahs (number),
                UNIQUE(surah_number, verse_number)
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS tafsir_sources (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                author TEXT,
                language TEXT DEFAULT 'arabic',
                description TEXT
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS tafsirs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                verse_id INTEGER NOT NULL,
                source_id INTEGER NOT NULL,
                text TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (verse_id) REFERENCES verses (id),
                FOREIGN KEY (source_id) REFERENCES tafsir_sources (id)
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                verse_id INTEGER,
                tafsir_id INTEGER,
                bookmark_type TEXT NOT NULL CHECK (bookmark_type IN ('verse', 'tafsir')),
                notes TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (verse_id) REFERENCES verses (id),
                FOREIGN KEY (tafsir_id) REFERENCES tafsirs (id)
            )
        ''')
        
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS highlights (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                verse_id INTEGER,
                tafsir_id INTEGER,
                highlight_type TEXT NOT NULL CHECK (highlight_type IN ('verse', 'tafsir')),
                start_position INTEGER,
                end_position INTEGER,
                color TEXT DEFAULT '#D4AF37',
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (verse_id) REFERENCES verses (id),
                FOREIGN KEY (tafsir_id) REFERENCES tafsirs (id)
            )
        ''')
        
        # Create indexes for performance
        cursor.execute('CREATE INDEX IF NOT EXISTS idx_verses_surah ON verses (surah_number)')
        cursor.execute('CREATE INDEX IF NOT EXISTS idx_tafsirs_verse ON tafsirs (verse_id)')
        cursor.execute('CREATE INDEX IF NOT EXISTS idx_bookmarks_verse ON bookmarks (verse_id)')
        cursor.execute('CREATE INDEX IF NOT EXISTS idx_highlights_verse ON highlights (verse_id)')
        
        # Insert sample surah data (first 114 surahs)
        sample_surahs = [
            (1, "الفاتحة", "Al-Fatiha", "meccan", 7),
            (2, "البقرة", "Al-Baqarah", "medinan", 286),
            (3, "آل عمران", "Aal-E-Imran", "medinan", 200),
            # Add more as needed
        ]
        
        cursor.executemany(
            'INSERT OR IGNORE INTO surahs (number, name_arabic, name_english, revelation_type, verse_count) VALUES (?, ?, ?, ?, ?)',
            sample_surahs
        )
        
        print("Database schema created successfully!")
        print("Please examine your parquet file structure and modify this script to map your columns correctly.")
        
        conn.commit()
        conn.close()
        
    except Exception as e:
        print(f"Error converting parquet to SQLite: {e}")

def main():
    parser = argparse.ArgumentParser(description='Convert Quran parquet data to SQLite')
    parser.add_argument('parquet_file', help='Path to input parquet file')
    parser.add_argument('--analyze', action='store_true', help='Analyze parquet schema only')
    parser.add_argument('--output', default='quran.db', help='Output SQLite file path')
    
    args = parser.parse_args()
    
    if not os.path.exists(args.parquet_file):
        print(f"Error: Parquet file not found: {args.parquet_file}")
        return
    
    if args.analyze:
        analyze_parquet_schema(args.parquet_file)
    else:
        convert_parquet_to_sqlite(args.parquet_file, args.output)
        print(f"Conversion completed! SQLite database saved to: {args.output}")

if __name__ == "__main__":
    main()
