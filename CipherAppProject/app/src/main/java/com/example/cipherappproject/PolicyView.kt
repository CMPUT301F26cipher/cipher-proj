package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: PolicyView.kt
Date Written: 2026-11-05
Author: Nethmini Mackenzy
Purpose: Placeholder policy and guidelines screen
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * Screen that displays the app's policy text in a scrollable column.
 */
@Composable
fun PolicyView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("policyView"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Policy and Guidelines", style = MaterialTheme.typography.headlineMedium)
        Text(text =
            "Last updated: November 29, 2026\n" +
                    "\n" +
                    "Welcome to the Starlit campsite app. This page explains how the app works, what we expect from everyone who uses it, and how your information is handled. Please read it before joining a lottery or listing a campsite.\n" +
                    "\n" +
                    "\n" +
                    "1. ABOUT THE APP\n" +
                    "\n" +
                    "Starlit connects campsite owners with people who want to camp. Popular campsites are booked through a fair lottery instead of first come, first served. Owners create lotteries for their campsites, entrants join the waitlist, winners are drawn at random, and winners then choose their dates.\n" +
                    "\n" +
                    "There are three kinds of profiles:\n" +
                    "- Entrants search for campsites, join lotteries, make reservations and leave ratings.\n" +
                    "- Owners list campsites, set availability, run lotteries and manage reservations.\n" +
                    "- Admins keep the app safe by removing campsites and profiles that break this policy.\n" +
                    "\n" +
                    "\n" +
                    "2. ACCOUNTS AND PROFILES\n" +
                    "\n" +
                    "2.1 Registration. To use the app you create a profile as an entrant or an owner. You must give your full name, an email address and a phone number. Please provide accurate details.\n" +
                    "\n" +
                    "2.2 One profile per device. Your profile is linked to your device through an anonymous installation ID. If you use the app on a new device, you will need to register again.\n" +
                    "\n" +
                    "2.3 Your responsibilities. You are responsible for all activity under your profile. Do not impersonate another person, and do not create profiles to get around a removal.\n" +
                    "\n" +
                    "2.4 Editing your profile. You can update your name, email address and phone number in Profile Settings at any time. Each must be valid before it can be saved.\n" +
                    "\n" +
                    "2.5 Deleting your profile. Entrants and owners can delete their own profile in Profile Settings. Deleting your profile also affects your activity:\n" +
                    "- If you are an entrant, your upcoming reservations are cancelled, the campsite owner is notified that the dates are open again, and your lottery waitlist spots are withdrawn.\n" +
                    "- If you are an owner, each of your campsites is removed as described in Section 11, including cancelling upcoming reservations and open lotteries.\n" +
                    "Past reservations, ratings, messages and notifications are kept as history. Admin profiles cannot be deleted from Profile Settings.\n" +
                    "\n" +
                    "\n" +
                    "3. THE LOTTERY SYSTEM\n" +
                    "\n" +
                    "3.1 How it works. An owner opens a lottery for one or more campsites with a registration period, a number of winners and an optional waitlist limit. Entrants join the waitlist during the registration period. When registration closes, winners are chosen at random.\n" +
                    "\n" +
                    "3.2 Joining the waitlist. You can join a lottery's waitlist only while its registration period is open. Registration is open from the start date to the end date, and both days are included. You can be on a lottery's waitlist once. You cannot join if:\n" +
                    "- the lottery is no longer open,\n" +
                    "- the registration period has not started or has ended, or\n" +
                    "- the owner set a waitlist limit and it has been reached.\n" +
                    "\n" +
                    "3.3 Leaving the waitlist. You can leave a waitlist any time before the draw. Leaving frees your spot if the owner set a limit. If registration is still open, you may join again.\n" +
                    "\n" +
                    "3.4 The draw. Winners are drawn automatically after the registration end date has passed. Everyone still on the waitlist is placed in a random order. The first people in that order, up to the number of winners the owner chose, become winners. Everyone else is marked not selected. The draw happens once per lottery, and the order is saved. No one, including owners and admins, can pick or change winners by hand. Entrants who left the waitlist are not included in the draw.\n" +
                    "\n" +
                    "3.5 Results. Every entrant is notified whether they won. Owners are notified when their lottery has been drawn.\n" +
                    "\n" +
                    "3.6 Winning is an offer, not a booking. A win gives you the chance to reserve a stay at one of the lottery's campsites. See Section 5.\n" +
                    "\n" +
                    "3.7 For owners creating a lottery.\n" +
                    "- Select at least one campsite. A lottery can only include campsites owned by you or by a co-owner you have added.\n" +
                    "- The registration end date cannot be in the past and cannot be before the start date.\n" +
                    "- The number of winners must be a whole number above 0.\n" +
                    "- The waitlist limit is optional. If you set one, it must be at least the number of winners, and later edits cannot lower it below the number of entrants already on the waitlist. Leave it empty for no limit.\n" +
                    "- Co-owners must have an owner account. If you remove a co-owner, their campsites are removed from the lottery too.\n" +
                    "- You can edit a lottery only while it is open. Once it has been drawn, it can no longer be edited.\n" +
                    "\n" +
                    "\n" +
                    "4. CAMPSITE LISTINGS\n" +
                    "\n" +
                    "4.1 What a listing contains. A listing includes the campsite name, location, description, amenities, search tags, maximum number of guests, price per night, a photo, house rules, policies and booking availability.\n" +
                    "\n" +
                    "4.2 Accuracy. Owners must describe their campsites honestly and keep information current. A campsite name and location are required. Maximum guests must be a whole number above 0, and price per night must be 0 or more.\n" +
                    "\n" +
                    "4.3 Availability. Owners set the dates a campsite can be booked. Dates that are already reserved are not offered to other entrants.\n" +
                    "\n" +
                    "4.4 Campsite rules and policies. Owners may add their own rules (for example quiet hours or fire safety) and policies (for example cancellation terms). Entrants are expected to read and follow the rules and policies of any campsite they book. The app's refund rules in Section 6 apply together with the campsite's own policies.\n" +
                    "\n" +
                    "4.5 Owner conduct. Owners must not discriminate against entrants, misrepresent a campsite, or cancel a reservation without good reason.\n" +
                    "\n" +
                    "\n" +
                    "5. BOOKING A CAMPSITE\n" +
                    "\n" +
                    "5.1 Who can book. Only an entrant who won a lottery can reserve from it, and only while their win is still an open offer.\n" +
                    "\n" +
                    "5.2 Choosing a stay. Winners pick one of the campsites in the lottery they won and choose their nights. The stay must be:\n" +
                    "- on dates the campsite has marked as available,\n" +
                    "- not in the past, and\n" +
                    "- one consecutive block of nights with no gaps.\n" +
                    "\n" +
                    "5.3 Price. The total price is the campsite's price per night multiplied by the number of nights, set at the time of booking. The price is recorded on your reservation and does not change afterward.\n" +
                    "\n" +
                    "5.4 Confirmation. When you reserve, you receive a confirmation notification with the campsite name, your dates and your reservation ID. Your lottery entry is then marked as accepted.\n" +
                    "\n" +
                    "5.5 Declining. A winner may decline the offer. A declined offer cannot be taken back.\n" +
                    "\n" +
                    "5.6 Payment. The app records prices and totals but does not process payments. Please follow the campsite owner's instructions for payment.\n" +
                    "\n" +
                    "\n" +
                    "6. CANCELLATIONS AND REFUNDS\n" +
                    "\n" +
                    "6.1 Cancelling a reservation. Entrants can cancel an active reservation before the stay has ended. Both the entrant and the campsite owner are notified. The dates become available again.\n" +
                    "\n" +
                    "6.2 Refund rule. If you cancel at least 7 days before your stay starts, you are owed a full refund of the total price. If you cancel less than 7 days before your stay starts, or after it has started, no refund is owed.\n" +
                    "\n" +
                    "6.3 No-refund campsites. If a campsite's policies state that it does not give refunds (for example \"No refunds\"), no refund is owed for a cancellation, even more than 7 days ahead. A policy that only limits refunds by time (for example \"No refunds after check-in\") does not cancel the 7-day rule.\n" +
                    "\n" +
                    "6.4 Owner rejections. An owner may reject an active reservation. The entrant is notified and the dates open up again. The same refund rule applies to rejections, based on the campsite's policies and how close the stay is.\n" +
                    "\n" +
                    "6.5 Removal by an admin. If an admin removes a campsite or a profile (Section 11), affected upcoming reservations are cancelled and entrants are notified of a full refund of the total price.\n" +
                    "\n" +
                    "6.6 Refunds are calculated, not paid by the app. The app works out and reports the refund owed. Because it does not process payments, any money is returned directly by the owner.\n" +
                    "\n" +
                    "6.7 Ended stays. A reservation whose stay has ended is a past reservation. It cannot be cancelled or rejected.\n" +
                    "\n" +
                    "\n" +
                    "7. RATINGS AND REVIEWS\n" +
                    "\n" +
                    "7.1 Who can rate. You can rate a campsite only through one of your own reservations, and only after your stay has ended. Cancelled and rejected reservations cannot be rated.\n" +
                    "\n" +
                    "7.2 One rating per reservation. Each reservation can be rated once.\n" +
                    "\n" +
                    "7.3 Format. A rating is 1 to 5 stars. A written review is optional and can be up to 500 characters.\n" +
                    "\n" +
                    "7.4 Review standards. Reviews must be honest, based on your own stay, and respectful. Do not post:\n" +
                    "- abusive, hateful, threatening or discriminatory language,\n" +
                    "- personal information about other people,\n" +
                    "- spam, advertising or unrelated content,\n" +
                    "- false claims, or reviews of a campsite you did not stay at.\n" +
                    "\n" +
                    "7.5 Moderation. Admins may remove a rating that breaks this policy. A removed rating cannot be edited or replaced by the entrant. Only active ratings with written reviews are shown on a campsite's page.\n" +
                    "\n" +
                    "\n" +
                    "8. NOTIFICATIONS AND MESSAGING\n" +
                    "\n" +
                    "8.1 Notifications. The app sends in-app notifications about lottery results, reservation confirmations, cancellations and rejections, and messages from owners. You can turn notifications on or off at any time in Profile Settings. If you turn them off, you will not receive new notifications.\n" +
                    "\n" +
                    "8.2 Owner messages to waitlists. Owners may send a message to everyone on one of their lottery's waitlists. A title and a message are both required. Use this only for matters related to the lottery or the campsite. Owners can review the messages they have sent.\n" +
                    "\n" +
                    "8.3 Conversations. Owners and entrants can message each other about a reservation. Messages are tied to that reservation and campsite.\n" +
                    "\n" +
                    "8.4 Communication standards. Be courteous. Do not send harassing, abusive, discriminatory, threatening or sexually explicit messages, spam, or anything illegal. Do not share another person's contact details without their permission. Messages that break these standards may be removed.\n" +
                    "\n" +
                    "\n" +
                    "9. YOUR INFORMATION AND PRIVACY\n" +
                    "\n" +
                    "9.1 What we collect.\n" +
                    "- Profile details: name, email address, phone number, role, profile picture (optional) and your notification setting.\n" +
                    "- A device identifier, which is an anonymous Firebase installation ID, used to link your profile to your device.\n" +
                    "- Activity: lottery entries and their results, reservations, ratings and reviews, notifications and messages.\n" +
                    "- Campsite information that owners provide, including photos.\n" +
                    "\n" +
                    "9.2 How we use it. We use your information to run the app: to create and manage your profile, run lotteries, make and manage reservations, send notifications, display ratings, and let admins enforce this policy.\n" +
                    "\n" +
                    "9.3 Who can see it.\n" +
                    "- Owners can see the name and contact details of entrants on their waitlists and reservations.\n" +
                    "- Entrants can see an owner's campsites and the contact details needed to arrange a stay.\n" +
                    "- Ratings and written reviews appear on the campsite's page.\n" +
                    "- Admins can see profile information and campsite records to carry out moderation.\n" +
                    "We do not sell your personal information.\n" +
                    "\n" +
                    "9.4 Where it is stored. App data is stored with Google Firebase (Cloud Firestore). Uploaded images are stored with Cloudinary. These service providers store the information on our behalf.\n" +
                    "\n" +
                    "9.5 Your choices. You can update your details, turn notifications off, and delete your profile at any time in Profile Settings.\n" +
                    "\n" +
                    "9.6 Retention. When a profile or campsite is deleted or removed, it is hidden and marked inactive instead of being erased. Past reservations, ratings, conversations and notifications may be kept as history, so owners, entrants and admins have an accurate record.\n" +
                    "\n" +
                    "9.7 Exports. Owners can download their reservation list as a CSV file. Keep that file private and use it only to manage your bookings.\n" +
                    "\n" +
                    "\n" +
                    "10. ACCEPTABLE USE\n" +
                    "\n" +
                    "You agree not to:\n" +
                    "- give false or misleading information,\n" +
                    "- list campsites you do not own or have no right to list,\n" +
                    "- enter lotteries to disrupt them, or use more than one profile to improve your chances,\n" +
                    "- try to rig, bypass or interfere with a lottery draw, or with the app's security or data,\n" +
                    "- harass, threaten or discriminate against other users,\n" +
                    "- post unlawful, offensive or infringing content, including photos you have no right to use,\n" +
                    "- use the app or other users' information for anything unrelated to booking and running campsites.\n" +
                    "\n" +
                    "\n" +
                    "11. ENFORCEMENT AND REMOVAL\n" +
                    "\n" +
                    "11.1 Admin action. Admins may remove a campsite or a profile that breaks this policy. Before removing, an admin is asked to confirm that the removal is for a violation of app policy.\n" +
                    "\n" +
                    "11.2 Removing a campsite. When a campsite is removed:\n" +
                    "- it is hidden from search, the owner's list and the admin list,\n" +
                    "- its upcoming reservations are cancelled and the entrants are notified of a full refund,\n" +
                    "- open lotteries that include only that campsite are cancelled,\n" +
                    "- its availability is switched off.\n" +
                    "Ratings, conversations, notifications and past reservations are kept as history.\n" +
                    "\n" +
                    "11.3 Removing a profile. When a profile is removed:\n" +
                    "- it is marked deleted and hidden from admin lists,\n" +
                    "- for an entrant, upcoming reservations are cancelled, the owner is told the dates are open, and waitlist spots are withdrawn,\n" +
                    "- for an owner, all of their campsites are removed as described above.\n" +
                    "A removed profile's device may register again, but a new profile does not restore the old one.\n" +
                    "\n" +
                    "11.4 Ratings. Admins may remove ratings that break Section 7 (see 7.5).\n" +
                    "\n" +
                    "\n" +
                    "12. SAFETY AND CAMPING GUIDELINES\n" +
                    "\n" +
                    "- Follow every rule and policy the campsite owner sets, including quiet hours, fire rules and waste rules.\n" +
                    "- Do not exceed the campsite's maximum number of guests.\n" +
                    "- Check weather, fire bans and access conditions before you travel. Owners may close a campsite at short notice for safety reasons, such as a wildfire.\n" +
                    "- Respect the land, wildlife and neighbours. Pack out what you pack in.\n" +
                    "- Arrive and leave within your reserved dates.\n" +
                    "- In an emergency, contact local emergency services first.\n" +
                    "\n" +
                    "\n" +
                    "13. CHANGES TO THIS POLICY\n" +
                    "\n" +
                    "We may update this policy from time to time. The \"Last updated\" date at the top shows when it last changed. Continuing to use the app after a change means you accept the updated policy.")
    }
}
/**
 * Lines 24 - 228:
 * Do not touch or change anything without my permission.
 * You have read access only.
 * I need you to generate dummy app policy and guidelines that can be copy and pasted in to the file PolicyView and that are accurate to the app that we have created.
 * Create it accurately and completely as app policy and guidelines would usually look.
 * A disclaimer will be added later, so no need to add that in right now.
 */