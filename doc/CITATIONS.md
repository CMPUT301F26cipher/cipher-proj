# AI DISCLOSURE LOG

Anthropic, Claude Opus 5.5, Debugging and setting up the pre-push wiki hook (core.hooksPath, PlantUML install, testing on the uml branch) on 2026-10-27
Anthropic, Claude Opus 5.5, Structuring the wiki sidebar and meeting minutes section on 2026-10-27

Anthropic, Claude Opus 5.5, "Provide the steps, files and code needed to implement the lottery draw" - LotteryDrawController.kt and the automatic draw in CampsiteApp.kt (US 02.05.01), 2026-11-19
Anthropic, Claude Opus 5.5, "Check whether these user stories and their acceptance criteria are met, and suggest tests to verify them" - review and tests for LotteryController.kt and LotteryBookingController.kt (US 02.04.01, 02.04.05, 02.04.07, 01.04.02), 2026-11-20
Anthropic, Claude Opus 5.5, "List the files to create or modify for the assigned notification user stories, starting with skeleton code" - NotificationController.kt, NotificationView.kt, ReservationCsv.kt, ProfileSettingsView.kt, 2026-11-20
Anthropic, Claude Opus 5.5, "Provide the code to complete the existing skeleton code so it meets the assigned user stories" - completed notification and CSV code, 2026-11-21
Anthropic, Claude Opus 5.5, "Suggest unit and UI tests for the notification features" - NotificationControllerTest.kt, NotificationViewTest.kt, ReservationCsvTest.kt, 2026-11-21
Anthropic, Claude Opus 5.5, "Explain how to implement owner waitlist notifications and co-owner support for multi-campsite lotteries" - waitlist messaging (US 02.10.01) and co-owners (US 02.04.08) in LotteryController.kt, LotteryForm.kt, CreateLotteryView.kt, EditLotteryView.kt, OwnerLotteriesView.kt, 2026-11-24
Anthropic, Claude Opus 5.5, "Provide KDoc and inline documentation for each file changed in my commits" - KDoc and inline comments for my lottery, notification and CSV files, 2026-11-28
Nov 25
https://medium.com/@paritasampa95/image-carousel-in-jetpack-compose-8f86464e5d7e
https://www.youtube.com/watch?v=_ejc7ZvncGg&t=3s

Nov 6
https://developer.android.com/develop/ui/compose/components/datepickers
https://www.geeksforgeeks.org/kotlin/datepicker-in-kotlin/
https://developer.android.com/develop/ui/compose/components/carousel
https://developer.android.com/develop/ui/compose/components/button
https://github.com/android/snippets/blob/b160bad98c32bcd4caad9a887add19fc28979284/compose/snippets/src/main/java/com/example/compose/snippets/components/Button.kt#L58-L63 
https://developer.android.com/training/testing/instrumented-tests

Nov 5, 2026
Google Search, https://developer.android.com/develop/ui/compose/quick-guides/content/load-images 
Google Search, https://kotlinlang.org/docs/collection-filtering.html 
Anthropic, Claude Opus 5.5, “clarify if i pull a copy of a list from a firebase database, should that be in a model then the model call the view to update it? or should it only be some times if the data needs to be sorted into different lists?”
https://www.atlassian.com/git/tutorials/comparing-workflows/feature-branch-workflow 
Google Search, https://docs.github.com/en/pull-requests/reference/branches
https://docs.github.com/en/pull-requests/how-tos/commit-changes/managing-branches-within-your-repository 

Oct 31, 2026 (SPOOKY)

Google Search, https://developer.android.com/codelabs/jetpack-compose-theming#0


Oct 30, 2026


https://kotlinlang.org/docs/enum-classes.html#working-with-enum-constants
Anthropic, Claude Opus 5.5, “what is the template of a helper function that handles data?”
Anthropic, Claude Opus 5.5, “in kdocs: https://kotlinlang.org/docs/kotlin-doc.html, clarify how the comments apply to non class functions and see if there is any more resources on kdoc formatting”
Google Search, https://developer.android.com/codelabs/jetpack-compose-basics#3

Take aways: 
Modifiers tell a UI element how to lay out, display, or behave within its parent layout.




Google Search, https://kotlinlang.org/docs/kotlin-doc.html
Anthropic, Claude Opus 5.5, “in kotlin, if two permission levels have the same view but display the other, is it better to have two separate compostables or just have one. assume you are a ta helping a student explain the idea of the pros and cons”
Anthropic, Claude Opus 5.5, Used to implement the lottery draw, including LotteryDrawController.kt and the automatic draw in CampsiteApp.kt (US 02.05.01), 2026-11-19

Anthropic, Claude Opus 5.5, Used to check whether the lottery user stories and their acceptance criteria were met, and to suggest tests for LotteryController.kt and LotteryBookingController.kt (US 02.04.01, 02.04.05, 02.04.07, 01.04.02), 2026-11-20

Anthropic, Claude Opus 5.5, Used to plan the files needed for the notification user stories and to generate skeleton code for NotificationController.kt, NotificationView.kt, ReservationCsv.kt and ProfileSettingsView.kt, 2026-11-20

Anthropic, Claude Opus 5.5, Used to complete the notification and CSV skeleton code so that it met the assigned user stories, 2026-11-21

Anthropic, Claude Opus 5.5, Used to suggest unit and UI tests for the notification features (NotificationControllerTest.kt, NotificationViewTest.kt, ReservationCsvTest.kt), 2026-11-21

Anthropic, Claude Opus 5.5, Used to explain how to implement owner waitlist notifications (US 02.10.01) and co-owner support for multi-campsite lotteries (US 02.04.08) in LotteryController.kt, LotteryForm.kt, CreateLotteryView.kt, EditLotteryView.kt and OwnerLotteriesView.kt, 2026-11-24

Anthropic, Claude Opus 5.5, Used to write KDoc and inline comments for the lottery, notification and CSV files changed in my commits, 2026-11-28

Anthropic, Claude Sonnet 5.5, Used to update the reservation and waitlist code to work with the new database API (commit f1ca6fb) and to resolve a branch merge (commit 03c29f0), 2026-11-19

Anthropic, Claude Opus 5.5, Used to update the lottery screens, app launch and navigation to work with the new database API (commits 14d75c2, aeaa669), 2026-11-19

Anthropic, Claude Opus 5.5, Used heavily for Google Maps and location API interaction in the map integration, 2026-11-29

Anthropic, Claude Opus 5.5, Used heavily for Cloudinary API interaction in the image integration, 2026-11-29

Anthropic, Claude Opus 5.5, "Create a test file for this view" (paraphrased; the respective view was given with the request) - test files for lottery, ratings and reviews, image integration, map integration, navigation, campsite, reservations and QR code. Some tests (such as form-filling tests) are mostly AI generated and others partly, 2026-11-19 to 2026-11-29

Anthropic, Claude Opus 5.5, Used at times throughout implementation to comment previously written code to match the team's formats, 2026-11-04 to 2026-11-30

Anthropic, Claude Opus 5.5, Used at times throughout implementation for refactoring and name changes, 2026-11-04 to 2026-11-30

Anthropic, Claude Opus 5.5, Used at times to handle some merge conflicts, 2026-11-19 to 2026-11-30

Anthropic, Claude Opus 5.5, used to create the pop up notification to confirm deletion in AdminCampsiteViews.kt (exact lines specified in file), 2026-11-27

Anthropic, Claude Opus 5.5, used to create the code in the file AdminNotificationLogView.kt, 2026-11-27

Anthropic, Claude Sonnet 5.5, used to create the dummy policy and guidelines text that goes in PolicyView.kt, 2026-11-29

Anthropic, Claude Opus 5.5, used to create tests for admin, profile editing and profile deletion, 2026-11-27

Anthropic, Claude Sonnet 5.5, used to create BookingCalendarTest, BookingPeriodTest, ReservationRefundTest, ReservationCsvTest, ReservationConfirmationMessageTest, and RejectReservationTest, 2026-11-21

Anthropic, Claude Sonnet 5.5, used to generate KDoc documentation to each source file that still needed it. No actual changes to code, 2026-11-28

Anthropic, Claude Sonnet 5.5, used to generate OwnerBookingCalendar for reservation, 2026-11-21

Anthropic, Claude Opus 5.5, used to help resolve merge conflicts with new UI, new AI additions/changes were made to the tests, 2026-11-30

Anthropic Claude Sonnet 5.5 was used to restyle the Jetpack Compose UI to match the provided mockups and rename the app to Starlit (commit 80f37fa, 2026-11-30).

1. Material 3 Theme

Replaced the old colour schemes with a unified light ColorScheme using navy, plum, and peach.

Introduced Young Serif and DM Sans typography.

Standardised spacing (10/12/28dp) and pill-shaped components.

2. Shared Composables (ui/components)

Created reusable components for bars, cards, buttons, text fields, chips, badges, segmented tabs, and dialogs.

Added loading and empty states, alongside Canvas-based artwork.

3. Page-by-Page Restyling

App shell and registration: New top and bottom navigation bars, illustrated welcome screen, and restyled forms.

Campsites and search: Summary cards, information tiles, placeholder artwork, and restyled filters.

Profile and admin: Card-based menus and lists, plus a two-column admin home grid.

Reservations and lotteries: Segmented tabs, status badges, colour-coded calendar, and win banner.

Messaging and notifications: Card-based lists, asymmetric chat bubbles, and unread indicators.

Map and QR: Theme-coloured markers and controls.
