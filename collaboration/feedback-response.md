# Response to Project Part 3 Feedback

Feedback received from the TA on Mon, Nov 23. Each item below states what was said, what we did, and what is still open.
"Open" means we have not addressed it yet.

## 1. Addressing Feedback
**Feedback:** Addressed feedback should be documented, preferably through numbered issues. The README is unfinished: it still has `[app name]` and an incomplete UML instructions section.

**Response:**
- This file is our written record of how we address each feedback item.
- **Open:** the README still contains the `[app name]` placeholder and the UML "how to edit" note (`README.md`). It needs the app name, set-up steps and PlantUML editing steps.
- **Open:** open a numbered GitHub issue for each item below and link it here.

## 2. Code Base of Prototype
**Feedback:** The prototype does not support half of the requirements. Database and UI exist, but end-to-end functionality is missing.

**Response:**
- **Open:** pick the main user flows (owner creates a campsite and lottery, entrant joins and is drawn, winner reserves) and make sure each one works from the UI through to Firestore.
- Check each flow against the user stories in the backlog and list the ones that still don't work.

## 3. Code Documentation
**Feedback:** Each source file needs a brief introductory comment (purpose or design pattern, plus outstanding issues). Model classes and their public methods need KDoc.

**Response:**
- Model classes, enums and repositories already have KDoc.
- After merging main, we re-checked every main source file and added KDoc to the declarations that were missing it: the conversation (messaging) screens, `ConversationRoutes`, `PolicyView`, `ReservationController`, `LotteryDrawController` and `MessagingPreviewActivity`.
- Comments that used `/* */` instead of `/** */` in `LotteryDrawController` were changed to KDoc.
- Not documented on purpose: `private` members, `override` methods, companion objects, and commented-out code.
- **Open:** confirm every file has an introductory header comment that lists outstanding issues, and add one where it is missing.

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
- The backlog is on the GitHub project board: https://github.com/orgs/CMPUT301F26cipher/projects/3/views/1
- **Open:** mark each finished user story as done on the board. The user story numbers (US xx.xx.xx) in the source file comments show which are implemented.

## 7. User Interface Mockups and Storyboard Sequences
**Feedback:** Updated.

**Response:** No action needed. We will keep the mockups in step with the final UI.

## 8. Sprint Planning and Reviews
**Feedback:** Planning is documented (`projectpart3taskdistribution.md`) but most progress came late. Feedback was sometimes ignored. Frequent absences meant no common vision, and work was spread out.

**Response:**
- A Project Part 4 task distribution is linked from the wiki.
- **Open:** plan work in smaller steps each week, assign each task to one owner, and have everyone read the feedback before each sprint.
- **Open:** everyone should attend team meetings, and absences should be reported ahead of time.

## 9. Demonstration
**Feedback:** Two team members did not attend the demo. The demo showed little integration.

**Response:**
- **Open:** all members attend the next demo.
- **Open:** demo complete flows (see item 2) so the integration between the screens, controllers and database is visible.

## 10. Tool Use
**Feedback:** Issues were not tracked, the backlog was not updated, and commit messages were a mix of useful and generic. Branches were used. Track issues in progress and have teammates review work.

**Response:**
- **Open:** every task gets a numbered GitHub issue, and each pull request links its issue (for example `Closes #12`).
- **Open:** every pull request gets at least one teammate review before merging.
- **Open:** commit messages should say what changed and why, not "fix" or "update".
