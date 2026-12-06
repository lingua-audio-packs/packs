# Animation plan: screens that need it, and where AnimationKit.kt goes

AnimationKit.kt (attached) is pure Jetpack Compose, no libraries, honors the system "remove animations" setting. Not compiled here: drop in, build, fix import drift. Change the package line per app.

## Effects in the kit (name: use)
- popIn(): cards, badges, chips appearing
- shakeOn(counter): wrong answer
- bounceOn(counter): right answer
- idleFloat(): mascot at rest
- pulse(): tap hints, daily-goal ring, Start button
- flameFlicker(): streak flame
- staggerIn(index): list rows entering
- animatedCount(n) / animatedProgress(p): XP, coins, progress bars and rings
- ConfettiBurst(fire, brandColors): lesson done, streak milestone
- CoinBurst(fire, coinBitmap): coins earned, chest open
- LevelUpRings(fire, color): level up
- MascotStage(pose, poses): swaps the six existing poses (Idle, Celebrating, Thinking, Oops, Streak, LevelUp) with squash-and-stretch
- AppTransitions.enter/exit: slide+fade between screens

## Urdu Rah 1.5.1 (read from source, file names real)
- CelebrationScreen.kt: MascotStage(Celebrating) + ConfettiBurst + animatedCount for XP + CoinBurst. Biggest win.
- HomeScreen.kt: HudhudBird idleFloat, ProgressRing animatedProgress, StatPill streak flameFlicker, cards staggerIn, DailyGoalCard pulse when almost done
- PathScreen.kt: LessonNode popIn on first show, current node pulse, trail stop reached = small bounce
- Quiz.kt (ChoiceCard), PracticeScreens.kt (QuickQuiz, Build game), GenQuizScreens.kt: right = bounceOn, wrong = shakeOn, mascot Oops/Celebrating via MascotStage
- GamesScreens.kt (MemoryGame, SprintGame): card flip (rotationY with camera distance), match = bounce, sprint streak = flameFlicker
- UnitTestScreen.kt: result = Celebrating or Thinking pose, count-up score, ConfettiBurst on pass
- ReviewScreens.kt: flashcard flip, grade buttons bounceOn, StatsScreen tiles staggerIn + animatedCount
- FoxMascot.kt / Common.kt: wrap in idleFloat; PrimaryButton press scale
- AppRoot.kt: AppTransitions between screens

## Python Path 1.1.11 (single MainActivity.kt, Compose)
- Lesson list / Practice banks: LazyColumn items staggerIn (watch the duplicate-key crash from the audit)
- Practice answer cards: bounceOn / shakeOn
- Review tab: save/unsave toggle bounceOn
- Audio play control: pulse while loading
- Search results: staggerIn
- Add a Celebrating pose + ConfettiBurst when a bank is finished (no screen for this yet)

## Python/English/Italian/German apps (EN, IT, DE not in my source set)
Same kit, same hookups as Urdu Rah: celebration screen, home mascot, path nodes, quiz right/wrong, game flip, test result, flashcards, stats. Confetti colors per app: PY mint/cobalt/lime-white, EN teal/cream/coral, IT terracotta/basil/sky, DE pine/alpine red/cream.

## Sprite and vector assets
- Poses already exist as PNGs (6 per mascot). MascotStage animates between them, so no new sprite sheets needed for v1.
- Coin PNG (all five apps) feeds CoinBurst. Chest PNG: open = scale-pop + CoinBurst.
- Lottie: not produced. Hand-built Lottie JSON would be unverified; the Compose kit covers every effect above. If you want Lottie later, the same list is the brief.
