#!/usr/bin/env python3
"""
Specialized Quran & Tafsir Parquet to SQLite Conversion Script
Converts the specific parquet dataset structure to our Android SQLite schema.
"""

import pandas as pd
import sqlite3
import argparse
import os
import hashlib
from pathlib import Path
from typing import Dict, Set

def create_database_schema(cursor):
    """Create the database schema for the Quran app."""
    
    # Create surahs table
    cursor.execute('''
        CREATE TABLE IF NOT EXISTS surahs (
            id INTEGER PRIMARY KEY,
            number INTEGER UNIQUE NOT NULL,
            name_arabic TEXT NOT NULL,
            name_english TEXT NOT NULL,
            revelation_type TEXT NOT NULL,
            verse_count INTEGER NOT NULL
        )
    ''')
    
    # Create verses table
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
    
    # Create tafsir_sources table
    cursor.execute('''
        CREATE TABLE IF NOT EXISTS tafsir_sources (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT UNIQUE NOT NULL,
            author TEXT,
            language TEXT DEFAULT 'arabic',
            description TEXT
        )
    ''')
    
    # Create tafsirs table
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
    
    # Create tables for app functionality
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
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_verses_number ON verses (verse_number)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_tafsirs_verse ON tafsirs (verse_id)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_tafsirs_source ON tafsirs (source_id)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_bookmarks_verse ON bookmarks (verse_id)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_highlights_verse ON highlights (verse_id)')

def extract_surah_number(surah_name: str) -> int:
    """Extract surah number from surah name using a mapping."""
    # Mapping of surah names to numbers
    surah_mapping = {
        "سُورَةُ الفَاتِحَة": 1, "سُورَةُ البَقَرَةِ": 2, "سُورَةُ آل عِمرَان": 3,
        "سُورَةُ النِّسَاء": 4, "سُورَةُ المَائِدَة": 5, "سُورَةُ الأنعَام": 6,
        "سُورَةُ الأعرَاف": 7, "سُورَةُ الأنفَال": 8, "سُورَةُ التوبَة": 9,
        "سُورَةُ يُونُس": 10, "سُورَةُ هُود": 11, "سُورَةُ يُوسُف": 12,
        "سُورَةُ الرَّعد": 13, "سُورَةُ إبراهِيم": 14, "سُورَةُ الحِجر": 15,
        "سُورَةُ النَّحل": 16, "سُورَةُ الإسرَاء": 17, "سُورَةُ الكَهف": 18,
        "سُورَةُ مَريَم": 19, "سُورَةُ طه": 20, "سُورَةُ الأنبيَاء": 21,
        "سُورَةُ الحَج": 22, "سُورَةُ المُؤمِنون": 23, "سُورَةُ النُّور": 24,
        "سُورَةُ الفُرقَان": 25, "سُورَةُ الشُّعَرَاء": 26, "سُورَةُ النَّمل": 27,
        "سُورَةُ القَصَص": 28, "سُورَةُ العَنكَبوت": 29, "سُورَةُ الرُّوم": 30
        # Add more mappings as needed
    }
    return surah_mapping.get(surah_name, 1)  # Default to 1 if not found

def extract_english_name(surah_name: str) -> str:
    """Extract English name from Arabic surah name."""
    english_mapping = {
        "سُورَةُ الفَاتِحَة": "Al-Fatiha", "سُورَةُ البَقَرَةِ": "Al-Baqarah", 
        "سُورَةُ آل عِمرَان": "Aal-E-Imran", "سُورَةُ النِّسَاء": "An-Nisa",
        "سُورَةُ المَائِدَة": "Al-Maidah", "سُورَةُ الأنعَام": "Al-An'am",
        # Add more mappings
    }
    return english_mapping.get(surah_name, "Unknown")

def extract_verse_number(ayah_text: str) -> int:
    """Extract verse number from ayah text - this is a simplified approach."""
    # In a real implementation, you'd need a more sophisticated method
    # For now, we'll use a counter per surah
    return 1  # Placeholder - will be handled by counter logic

def parse_tafsir_source(tafsir_book: str) -> tuple:
    """Parse tafsir source to extract name and author."""
    if "تفسير" in tafsir_book:
        parts = tafsir_book.split("/ ")
        if len(parts) >= 2:
            name = parts[0].strip()
            author_part = parts[1].strip()
            # Extract author name (before parentheses)
            if "(" in author_part:
                author = author_part.split("(")[0].strip()
            else:
                author = author_part
            return name, author
    return tafsir_book.strip(), None

def convert_parquet_files_to_sqlite(parquet_files: list, sqlite_output_path: str):
    """Convert multiple parquet files to SQLite database."""
    
    conn = sqlite3.connect(sqlite_output_path)
    cursor = conn.cursor()
    
    try:
        # Create schema
        create_database_schema(cursor)
        
        # Track unique surahs and tafsir sources
        surahs_data = {}
        tafsir_sources = {}
        tafsir_source_counter = 1
        
        # Process each parquet file
        total_rows = 0
        for parquet_file in parquet_files:
            print(f"Processing {parquet_file}...")
            df = pd.read_parquet(parquet_file)
            total_rows += len(df)
            
            # Track verse numbers per surah
            surah_verse_counters = {}
            
            for _, row in df.iterrows():
                surah_name = row['surah_name']
                revelation_type = row['revelation_type'].lower()
                ayah_text = row['ayah']
                tafsir_book = row['tafsir_book']
                tafsir_content = row['tafsir_content']
                
                # Extract surah info
                surah_number = extract_surah_number(surah_name)
                english_name = extract_english_name(surah_name)
                
                # Track verse number per surah
                if surah_number not in surah_verse_counters:
                    surah_verse_counters[surah_number] = 0
                surah_verse_counters[surah_number] += 1
                verse_number = surah_verse_counters[surah_number]
                
                # Store surah data
                if surah_number not in surahs_data:
                    surahs_data[surah_number] = {
                        'name_arabic': surah_name,
                        'name_english': english_name,
                        'revelation_type': revelation_type,
                        'verse_count': 0
                    }
                surahs_data[surah_number]['verse_count'] = max(
                    surahs_data[surah_number]['verse_count'], 
                    verse_number
                )
                
                # Parse tafsir source
                tafsir_name, author = parse_tafsir_source(tafsir_book)
                if tafsir_name not in tafsir_sources:
                    tafsir_sources[tafsir_name] = {
                        'id': tafsir_source_counter,
                        'author': author,
                        'language': 'arabic'
                    }
                    tafsir_source_counter += 1
                
                # Insert verse
                cursor.execute('''
                    INSERT OR IGNORE INTO verses 
                    (surah_number, verse_number, arabic_text) 
                    VALUES (?, ?, ?)
                ''', (surah_number, verse_number, ayah_text))
                
                # Get verse ID
                cursor.execute('''
                    SELECT id FROM verses 
                    WHERE surah_number = ? AND verse_number = ?
                ''', (surah_number, verse_number))
                verse_id = cursor.fetchone()[0]
                
                # Insert tafsir
                source_id = tafsir_sources[tafsir_name]['id']
                cursor.execute('''
                    INSERT INTO tafsirs (verse_id, source_id, text) 
                    VALUES (?, ?, ?)
                ''', (verse_id, source_id, tafsir_content))
        
        # Insert surahs
        for number, data in surahs_data.items():
            cursor.execute('''
                INSERT OR REPLACE INTO surahs 
                (number, name_arabic, name_english, revelation_type, verse_count)
                VALUES (?, ?, ?, ?, ?)
            ''', (number, data['name_arabic'], data['name_english'], 
                  data['revelation_type'], data['verse_count']))
        
        # Insert tafsir sources
        for name, data in tafsir_sources.items():
            cursor.execute('''
                INSERT OR REPLACE INTO tafsir_sources 
                (id, name, author, language) 
                VALUES (?, ?, ?, ?)
            ''', (data['id'], name, data['author'], data['language']))
        
        conn.commit()
        
        print(f"\n=== Conversion Completed ===")
        print(f"Total rows processed: {total_rows}")
        print(f"Unique surahs: {len(surahs_data)}")
        print(f"Unique tafsir sources: {len(tafsir_sources)}")
        print(f"SQLite database created: {sqlite_output_path}")
        
        # Verify data
        cursor.execute("SELECT COUNT(*) FROM verses")
        verse_count = cursor.fetchone()[0]
        cursor.execute("SELECT COUNT(*) FROM tafsirs")
        tafsir_count = cursor.fetchone()[0]
        
        print(f"Unique verses: {verse_count}")
        print(f"Total tafsir entries: {tafsir_count}")
        
    except Exception as e:
        print(f"Error during conversion: {e}")
        conn.rollback()
        raise
    finally:
        conn.close()

def main():
    parser = argparse.ArgumentParser(description='Convert Quran parquet data to SQLite')
    parser.add_argument('parquet_dir', help='Directory containing parquet files')
    parser.add_argument('--output', default='quran.db', help='Output SQLite file path')
    
    args = parser.parse_args()
    
    parquet_dir = Path(args.parquet_dir)
    if not parquet_dir.exists():
        print(f"Error: Directory not found: {parquet_dir}")
        return
    
    # Find all parquet files
    parquet_files = list(parquet_dir.glob("*.parquet"))
    if not parquet_files:
        print(f"Error: No parquet files found in {parquet_dir}")
        return
    
    print(f"Found {len(parquet_files)} parquet files:")
    for f in parquet_files:
        print(f"  - {f.name}")
    
    convert_parquet_files_to_sqlite(parquet_files, args.output)

if __name__ == "__main__":
    main()
