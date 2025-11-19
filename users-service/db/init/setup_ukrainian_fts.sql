-- Створюємо словник ispell на базі hunspell файлів
CREATE TEXT SEARCH DICTIONARY uk_ispell (
    TEMPLATE = ispell,
    DictFile = uk_UA,
    AffFile  = uk_UA,
    StopWords = ukrainian
);

-- Створюємо конфігурацію "uk" на основі simple
CREATE TEXT SEARCH CONFIGURATION uk ( COPY = simple );

-- Підключаємо словник до конфігурації
ALTER TEXT SEARCH CONFIGURATION uk
    ALTER MAPPING FOR word, asciiword, hword, hword_part WITH uk_ispell;
