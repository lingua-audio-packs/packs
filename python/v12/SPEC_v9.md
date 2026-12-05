# Python Path native brief v9 (content blocks, audio pack v4, fonts)
1. Code blocks: render each `code` block from content_blocks.json in its own box (JetBrains Mono, keep newlines and indentation, horizontal scroll, copy and run buttons). Never render lesson HTML as one text string. A gate must fail if a rendered code block longer than 70 characters has no line break. Output blocks (class out in the HTML) show the expected result under the code.
2. Audio pack v4 (python_path_audio_pack_v5.zip, 887 mp3, 24.5 MB, sha256 4ff85f7634ff7486c07109e889ea36218f1cb5e7c5ce086a4e99d851d0a879d2). File names: nar/les_<stage>_<fnv32(title)>.mp3 lesson opening paragraph (en), nar/lar_<stage>_<fnv32(title)>.mp3 Arabic summary, nar/trm_<fnv32(word)>.mp3 and nar/tra_<fnv32(word)>.mp3 term in English and its Arabic meaning, nar/<8 hex>.mp3 guide lines (hash of who|lang|text, see the web source). fnv32 is FNV-1a over UTF-16 code units. jobs.json lists every file with its text and voice. One plain play button per clip, no labels. Priority: human clip, then neural clip, then device voice last.
3. Voices (edge-tts, free): en-US-AndrewNeural lessons, en-GB-RyanNeural, en-US-AriaNeural, en-US-GuyNeural for the guide cast; Arabic ar-SY-LaithNeural, ar-LB-RamiNeural, ar-SY-AmanyNeural, ar-JO-TaimNeural. Round trip check (Whisper small): English 0.97 word match on 9 samples. Arabic is not verified by machine (ASR scores 0.2 to 0.5 for both a Saudi and a Syrian voice, so the test cannot judge it): needs a human ear.
4. Fonts (SIL OFL): JetBrains Mono 400 and 700 (43 KB) for code; Noto Naskh Arabic 400 and 700 arabic subset (106 KB) for Arabic study text including harakat; UI keeps the rounded fonts.
5. Arabic search: arabic_gloss_ar_en.json (13k forms, Wiktionary CC BY-SA, attribution needed).
6. Lesson rewrite pattern (NumPy sections 5 and 6 done): one idea per step, a small example first, the code box, the expected output, then a line-by-line explanation. flagged.json lists 15 more lessons the density audit flagged.
7. Lessons rewritten so far in the readable format: NumPy sections 5 and 6, Searching and sorting sections 1 and 3 (outputs run for real).
8. Also rewritten: os, pathlib, shutil section 4 (safe organiser).

## v12 additions
- content_blocks block types: heading, lead, p, bullet, table_row, code, output. "output" is expected program output (show as a plain text box, never runnable).
- Each code block has lang (python, javascript, html, shell, sql, dockerfile, toml, text, traceback), runnable (bool), run_status (tested_ok, not_runnable, display_only) and reason when not runnable.
- Offer Run only when runnable is true. Text is exact (newlines and indentation kept). Each runnable block is self-contained and runs alone in an empty writable working folder.
- Async blocks use top-level await: use an async-capable runner or wrap in asyncio.run.
