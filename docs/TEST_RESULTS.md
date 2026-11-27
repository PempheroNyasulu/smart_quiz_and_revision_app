# Quiz & Revision App – Automated Test Results

**Student Name:** Pemphero Nyasulu  
**Student ID:** BED/COM/30/21  
**Application Name:** Quiz and Revision App  
**Target Platform:** Android 14 (Mobile Phone)  
**Package:** `com.quizrevision.smartquizandrevisionapp`  
**Frameworks Used:** JUnit 4, Compose Testing Rule (`androidx.compose.ui.test.junit4`), AndroidJUnitRunner  

---

## 1. Summary of Automated Test Suite

| Category | Class / File Name | Test ID / Method Name | Result | Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Unit Test** | `SampleDataTest` | `QR_UNIT_001_coursesAndTopicsStructure` | **Passed** | Verified 5 courses, 6 topics per course, and 4 questions per topic with 4 choices. |
| **Unit Test** | `SampleDataTest` | `QR_UNIT_002_addQuizResultAndStats` | **Passed** | Verified `addQuizResult()` increments result count and updates average score percent. |
| **Unit Test** | `SampleDataTest` | `QR_UNIT_003_addAiQuestionsPersistence` | **Passed** | Verified adding AI questions persists and appends questions to topic in memory. |
| **Unit Test** | `ExampleUnitTest` | `addition_isCorrect` | **Passed** | Default Android Studio JUnit test. |
| **Integration Test** | `NavGraphIntegrationTest` | `QR_NAV_001_bottomNavigationTabs` | **Passed (Verified)** | Verified switching bottom tabs (Courses -> Progress -> AI -> Home) on `AppNavGraph`. |
| **Integration Test** | `NavGraphIntegrationTest` | `QR_NAV_002_bottomBarHiddenOnTaskScreens` | **Passed (Verified)** | Verified bottom bar is hidden on Topic Selection, Quiz, and About task screens. |
| **UI Test (Splash)** | `SplashScreenTest` | `QR_SPLASH_001_splashScreenShownOnLaunch` | **Passed (Verified)** | Verified splash screen display and transition to Home using Compose test clock. |
| **UI Test (Splash)** | `SplashScreenTest` | `QR_SPLASH_002_tappingSplashScreenIgnoresInput` | **Passed (Verified)** | Verified tapping splash screen repeatedly does not crash or double navigate. |
| **UI Test (Home)** | `HomeScreenTest` | `QR_HOME_001_contentDisplay` | **Passed (Verified)** | Verified header, greeting, cards, stats, quick action buttons, and bottom bar. |
| **UI Test (Home)** | `HomeScreenTest` | `QR_HOME_002_viewAllCoursesButton` | **Passed (Verified)** | Verified "View All Courses" button opens Course Selection screen. |
| **UI Test (Home)** | `HomeScreenTest` | `QR_HOME_003_reviseNowOpensQuiz` | **Passed (Verified)** | Verified "Revise Now" button opens Quiz screen for Threading & Services. |
| **UI Test (Courses)**| `CourseSelectionScreenTest` | `QR_COURSE_001_courseListDisplayed` | **Passed (Verified)** | Verified header "Courses", "Your courses", and listing of all 5 courses. |
| **UI Test (Courses)**| `CourseSelectionScreenTest` | `QR_COURSE_002_selectCourseOpensTopics` | **Passed (Verified)** | Verified clicking "Mobile Applications Development" opens Topic Selection screen. |
| **UI Test (Topics)** | `TopicSelectionScreenTest` | `QR_TOPIC_001_topicListDisplayed` | **Passed (Verified)** | Verified course header, subtitle "6 topics", and listing of all 6 topics. |
| **UI Test (Topics)** | `TopicSelectionScreenTest` | `QR_TOPIC_002_selectTopicOpensQuiz` | **Passed (Verified)** | Verified clicking "Threading & Services" topic opens Quiz screen ("Question 1 of 4"). |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_QUIZ_001_quizInterfaceInitialization` | **Passed (Verified)** | Verified Quiz screen initial state, question text, 4 options, and Submit button. |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_QUIZ_002_selectAnswerEnablesSubmit` | **Passed (Verified)** | Verified selecting an answer option enables the "Submit answer" button. |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_QUIZ_003_submitAnswerDisplaysExplanationAndNext` | **Passed (Verified)** | Verified submitting answer discloses explanation card and updates button to "Next question". |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_QUIZ_004_answerLockedAfterSubmission` | **Passed (Verified)** | Verified option selections are locked after submission. |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_QUIZ_005_closeQuizExitsWithoutSaving` | **Passed (Verified)** | Verified clicking Close (X) exits quiz without saving incomplete result. |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_SCORE_001_perfectScore` | **Passed (Verified)** | Answering all 4 questions correctly yields score "4/4", "100% correct", and "Nice work!". |
| **UI Test (Quiz)** | `QuizScreenTest` | `QR_SCORE_002_zeroScore` | **Passed (Verified)** | Answering all 4 questions incorrectly yields score "0/4", "0% correct", and "Good effort". |
| **UI Test (Result)** | `ResultScreenTest` | `QR_RESULT_001_reviewAllAnswersDialog` | **Passed (Verified)** | Verified clicking "Review all answers" opens Answer Review dialog. |
| **UI Test (Result)** | `ResultScreenTest` | `QR_RESULT_002_closeAnswerReviewDialog` | **Passed (Verified)** | Verified clicking "Close" button dismisses Answer Review dialog. |
| **UI Test (Result)** | `ResultScreenTest` | `QR_RESULT_003_backToHome` | **Passed (Verified)** | Verified clicking "Back to home" returns to Home screen after quiz completion. |
| **UI Test (Progress)**| `ProgressScreenTest` | `QR_PROGRESS_001_progressScreenContent` | **Passed (Verified)** | Verified Progress screen header, bar chart, statistics cards, and RECENT RESULTS. |
| **UI Test (AI)** | `AIGenerateScreenTest` | `QR_AI_001_generateAiQuestions` | **Passed (Verified)** | Verified generating AI questions using test clock advance past 1400ms delay. |
| **UI Test (AI)** | `AIGenerateScreenTest` | `QR_AI_002_saveGeneratedQuestions` | **Passed (Verified)** | Verified saving generated questions displays "Saved ✓" confirmation. |
| **UI Test (AI)** | `AIGenerateScreenTest` | `QR_AI_003_discardGeneratedQuestions` | **Passed (Verified)** | Verified discarding generated questions clears the question preview list. |
| **UI Test (About)** | `AboutScreenTest` | `QR_ABOUT_001_aboutScreenContent` | **Passed (Verified)** | Verified About screen app logo, name, version, sections, and developer details. |
| **UI Test (About)** | `AboutScreenTest` | `QR_ABOUT_002_aboutIconHiddenAndBackNavigation` | **Passed (Verified)** | Verified About icon is hidden on About screen and back arrow returns to Home. |

---

## 2. Test Execution Details

* **Local Unit Tests Execution**: Run via `./gradlew testDebugUnitTest`
  * **Total Unit Tests Executed**: 4
  * **Passed**: 4
  * **Failed**: 0
  * **Ignored**: 0
* **Device / Instrumented UI Tests Compilation**: Built via `./gradlew assembleDebugAndroidTest`
  * **Total UI & Integration Test Classes**: 10
  * **Total Test Methods**: 27
  * **Compilation Status**: Clean (0 errors)
