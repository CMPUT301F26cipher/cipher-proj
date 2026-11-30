# Response to Project Part 3 Feedback

Feedback received from the TA on Mon, Nov 23. Each item below states what was said, what we did, and what is still open.
"Open" means we have not addressed it yet.

## 1. Addressing Feedback
**Feedback:** Addressed feedback should be documented, preferably through numbered issues. The README is unfinished: it still has `[app name]` and an incomplete UML instructions section.

**Response:**
- This file is our written record of how we address each feedback item.
- The README is currently being worked on. The app name is now Starlit, and will be implemented as such in the app, UML, and wherever else it is needed.
- UML is being worked on as of now by Shira.

## 2. Code Base of Prototype
**Feedback:** The prototype does not support half of the requirements. Database and UI exist, but end-to-end functionality is missing.

**Response:**
- The prototype is now fully implemented. Requirements are met, the app is fully functional. 
- Only outstanding issues are visual (comments, UX/UI, UML, documentation)

## 3. Code Documentation
**Feedback:** Each source file needs a brief introductory comment (purpose or design pattern, plus outstanding issues). Model classes and their public methods need KDoc.

**Response:**
- Model classes, enums and repositories already have KDoc.
- After merging main, we re-checked every main source file and added KDoc to the declarations that were missing it: the conversation (messaging) screens, `ConversationRoutes`, `PolicyView`, `ReservationController`, `LotteryDrawController` and `MessagingPreviewActivity`.
- Comments that used `/* */` instead of `/** */` in `LotteryDrawController` were changed to KDoc.
- Not documented on purpose: `private` members, `override` methods, companion objects, and commented-out code.
- What's left is to confirm every file has an introductory header comment that lists outstanding issues, and add one where it is missing.

## 4. Test Cases
**Feedback:** `LotteryControllerTest` and `LotteryBookingControllerTest` had ignored tests with `TODO()`. There are no meaningful unit tests for the data models. Model, controller and intent tests are mostly missing. Tests must run real application logic, make meaningful assertions and use realistic data.

**Response:**
- The ignored tests and `TODO()` implementations are gone. No `@Ignore` or `TODO()` remains in `src/test` or `src/androidTest`.
- **Open:** add unit tests for the data models (`Campsite`, `Lottery`, `Reservation`, `Profile`, and the others): defaults, `copy`, and any status or validation logic.
- **Open:** review the existing controller and `androidTest` flow tests to make sure each asserts real behavior, and add intent tests where missing.

## 5. Object-Oriented Design
**Feedback:** The UML class diagram does not record multiplicities correctly. They should be marked on both ends.

**Response:**
- The final diagrams are in `doc/final-uml-wiki/class-diagrams`, with one diagram per feature.
- **Open:** check every association in each diagram and add the multiplicity on both ends.

## 6. Product Backlog
**Feedback:** We did not update the user stories that are done. The backlog is barely used.

**Response:**
- The backlog has now been actively used and updated according to what is done, and what is in progress/needs review. Everyone in the group was responsible for marking their contributions to user stories, and almost everything is marked accordingly.

## 7. User Interface Mockups and Storyboard Sequences
**Feedback:** Updated.

**Response:** No action needed. We will keep the mockups in step with the final UI.

## 8. Sprint Planning and Reviews
**Feedback:** Planning is documented (`projectpart3taskdistribution.md`) but most progress came late. Feedback was sometimes ignored. Frequent absences meant no common vision, and work was spread out.

**Response:**
- A Project Part 4 task distribution is linked from the wiki.
- We have all met together both in-person and online to reallocate tasks and update each other on what we've completed.
- Any absences were made up for through messaging or calls

## 9. Demonstration
**Feedback:** Two team members did not attend the demo. The demo showed little integration.

**Response:**
- **Open:** demo now shows proper integration of all files so the integration between the screens, controllers and database is visible.

## 10. Tool Use
**Feedback:** Issues were not tracked, the backlog was not updated, and commit messages were a mix of useful and generic. Branches were used. Track issues in progress and have teammates review work.

**Response:**
- Every task gets a numbered GitHub issue, and each pull request links its issue.
- Every pull request gets at least one teammate review before merging.
- Commit messages should say what changed and why, not simply saying "fix" or "update".
- Backlog is consistently updated by all group members
