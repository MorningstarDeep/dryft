# DRYFT
## Product Document — Version 1.0
### June 2026
*Confidential & Proprietary*

---

> *Your time is drifting. Now you can see it.*

---

# 1. Vision

Dryft is a personal finance app for your time.

Every day you receive 86,400 Rifts — one for every second in a day. Dryft tracks exactly where those Rifts go across every app on your phone, and presents your life back to you as bank statements, merchant transactions, and financial summaries.

The goal is not to make users productive. The goal is to make time spending visible, emotional, and intentional — through a mental model people already understand deeply: money.

> *"You spent 4,200 Rifts on Instagram today." hits differently than "You used Instagram for 1 hour 10 minutes." That shift in mental model is the entire product.*

## Core Philosophy

- People understand money better than time
- Everyone tracks where their money goes. Almost nobody knows where their life goes.
- Dryft applies banking concepts to time — not as a gimmick, but as a genuine reframe
- The goal is not guilt. The goal is awareness.
- Every statistic must answer: So what?
- Beautiful enough that users want to share it

## The One Sentence

> Dryft is the banking app for your time — tracking every second you spend, compiled into statements and wraps you actually want to read.

---

# 2. The Currency — Rifts

Every day, every user receives exactly 86,400 Rifts. One Rift per second.

| Property | Value |
|---|---|
| Daily allocation | 86,400 Rifts |
| Reset time | Midnight (12:00 AM) |
| Carry forward | Not possible — unused Rifts expire at midnight |
| Currency symbol | ⟁ (to be finalised with visual identity) |
| Currency name | Rifts |

## Dual Display System

Every Rift value in the app shows a human-readable time bracket alongside it. The Rift value is the identity. The time bracket is the translation. Users never do the math themselves.

| Context | Lead With | Bracket Style |
|---|---|---|
| Live balance / countdown | Rifts | Precise — 12h 4m left today |
| Transactions / receipts | Rifts | Precise — 1h 12m |
| Weekly / monthly statements | Rifts | Approximate — roughly 22 hours |
| Shareable cards | Hours / Days | Rifts in small text below |
| Yearly wrap | Rifts first | Spell out progressively, no bracket |

> Rule: Always lead with Rifts. Always provide the time bracket. Never make the user calculate.

---

# 3. Platform & Rollout

| Phase | Platform |
|---|---|
| Phase 1 | Android |
| Phase 2 | iOS |
| Phase 3 | Chrome Extension |
| Phase 4 | Windows & Mac desktop |

All phases feed into one unified Dryft wallet. Cross-device data merges seamlessly from Phase 3 onwards.

---

# 4. App Structure — Five Sections

## 4.1 Wallet (Home Screen)

The home screen. The first thing a user sees every time they open Dryft. Designed exactly like a banking app home screen — not a dashboard, not a chart. Just a live balance and a transaction list.

```
Today's Balance
43,280 Rifts  (12h 1m left today)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Today's Transactions

+86,400   Income (Day started)
−28,800   Sleep           (8h 0m)
 −5,420   Instagram       (1h 30m)
 −3,920   YouTube         (1h 5m)
 −1,840   WhatsApp        (30m)
 −2,200   Chrome          (36m)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Biggest Purchase:    Instagram
Biggest Investment:  Sleep
Unlocks today:       147
Longest session:     Instagram (51 min)
```

Key elements on the Wallet screen:

- Live draining balance — updates in real time
- Time bracket always visible next to balance
- Transactions listed exactly like a bank statement
- Biggest Purchase (most Rifts spent on one merchant)
- Biggest Investment (most valuable time — learning, health)
- Unlock count — how many times phone was picked up today
- No charts. No graphs. Only transactions.

---

## 4.2 Transactions

Every app interaction becomes a transaction. Every session is logged with merchant name, Rifts spent, time bracket, and timestamp.

```
09:12   Instagram   −420 Rifts  (7m)
09:28   YouTube     −820 Rifts  (13m)
10:03   Chrome      −640 Rifts  (10m)
11:44   Spotify     −310 Rifts  (5m)
```

Transactions are grouped by category:

- **Entertainment** — Instagram, YouTube, Netflix, TikTok
- **Communication** — WhatsApp, Telegram, Gmail, Messages
- **Learning** — Duolingo, Kindle, Coursera, Podcasts
- **Productivity** — Notion, Calendar, Docs, Sheets
- **Finance** — GPay, CRED, Zerodha, Banking apps
- **Health** — Step counters, Meditation, Sleep apps
- **Utilities** — Settings, Camera, Calculator
- **Navigation** — Maps, Uber, Ola
- **Shopping** — Amazon, Flipkart, Myntra

Users can manually recategorise any app after onboarding. Instagram may be Entertainment for one person and Business for another. Default categories are smart — recategorisation is never a required setup step.

---

## 4.3 Statements

The most important feature. Statements are the product. Not dashboards. Not graphs. Every statement reads like Spotify Wrapped mixed with a bank statement.

### Daily Statement

Delivered every night at 11:00 PM. Reads in under 10 seconds. Designed exactly like a bank statement — no prose, no charts, no explanation.

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
DRYFT — DAILY STATEMENT
June 26
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Income              +86,400
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Sleep               −28,800   (8h)
Instagram            −5,420   (1h 30m)
YouTube              −3,920   (1h 5m)
Chrome               −2,200   (36m)
WhatsApp             −1,840   (30m)
Camera                 −860   (14m)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Remaining            43,360
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Biggest Purchase:    Instagram
Biggest Investment:  Sleep
Unlocks today:       147
Longest session:     Instagram (51 min)

You spent 73% of your entertainment
budget on Instagram today.
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

---

### Weekly Statement

Story format. Multiple swipeable cards. Feels like a narrative, not a report.

| Slide | Content | Purpose |
|---|---|---|
| 1 | You received 604,800 Rifts this week. | Scale — make the number feel real |
| 2 | Your biggest expense was Instagram — 81,240 Rifts. | The main reveal |
| 3 | Your best investment: Sleep. 56 hours. | Positive framing |
| 4 | You opened WhatsApp 814 times. Instagram 412 times. That number is crazy. | The shocking stat people share |
| 5 | Most expensive minute: Tuesday 11:43 PM. You opened Instagram for 3 minutes. Stayed 51. 😂 | The relatable moment |
| 6 | Your average Instagram session starts as 4 minutes. Ends as 51. | The storytelling slide |
| 7 | You spent less on Instagram than 73% of Dryft users this week. | Anonymous benchmark |
| 8 | Your Portfolio Health this week: 68/100 | The score — context for next week |

---

### Monthly Statement

Spotify Wrapped style. Swipeable cards. Human comparisons instead of raw numbers.

Example card sequence:

```
You spent 18h 42m on Instagram.
↓
Enough time to watch 9 movies.
↓
Or read 2 books.
↓
Or drive from Delhi to Jaipur.
↓
This month's Most Expensive Merchant: Instagram
↓
Your Late Night Tax: 11 hours after midnight.
↓
You could recover 7 hours next month
just by sleeping before midnight.
↓
You spent less on social media than
61% of Dryft users this month.
```

---

### Yearly Wrap — The Signature Feature

Generated every January. The feature users wait for. Behind the Pro paywall. The equivalent of Spotify Wrapped for your time.

```
YOUR LIFE IN 2026
↓
You received
31,622,400 Rifts.
↓
Your biggest expense:
Instagram — 2,814,300 Rifts
↓
You slept 119 days.
↓
You listened to music for 18 days.
↓
You spent 37 days learning. 📚
↓
You reduced Instagram by 41%
compared to last year.
↓
Your longest focus session: 5h 12m.
↓
You spent more time learning this year
than wasting.
That's a first.
```

---

## 4.4 Insights

Small, surprising discoveries. Not analytics. Each insight readable in under 5 seconds. Delivered as cards in the Insights tab, refreshed weekly.

Examples:
- Your Instagram spending doubles after 10 PM.
- You use YouTube most after stressful workdays.
- Your average unlock lasts 11 minutes.
- Friday evenings cost twice as much as Mondays.
- You save more Rifts on weekends than weekdays.
- Your Instagram sessions that start as 4 minutes average 51 minutes.

---

## 4.5 Profile

Your financial identity on Dryft. Shows lifetime stats and earned identity.

- Lifetime Rifts Received
- Lifetime Rifts Spent
- Average Daily Screen Time
- Current Quest Streak
- Biggest Monthly Improvement
- Top Categories (breakdown of your life by category)
- Personal Records — longest scroll, biggest improvement, cheapest day
- Spender Type — your personality, evolves over time
- Portfolio Net Worth — your intentionality ratio
- Badges and achievements earned

---

# 5. Merchant Pages

Every app on your phone gets its own merchant page — like a payee profile in a banking app combined with a stock ticker. This is where power users live.

Each merchant page shows:

- Total Rifts spent this month (with time bracket)
- Daily average
- Stock-style trend — up or down vs. last period
- Most expensive session ever
- Unlock count — how many times opened today and this week
- First session / last session today
- Month-over-month status: Overvalued / Stable / Improving
- Category (editable)
- Subscription status — apps opened every day = Recurring Subscription

## The Stock Market View

The Transactions tab features a ticker-style view of all merchants:

```
INST    ↑ 12%    5,420 Rifts    📈  Entertainment
YT      ↓  8%    3,920 Rifts    📉  Entertainment
WSAP    ↓ 31%    1,840 Rifts    📈  Communication
CHRM    →  0%    2,200 Rifts    ➡️  Productivity
```

Up = spent more than yesterday. Down = spent less. Once a week, one app gets flagged as **Overvalued** — you're spending more on it than it's returning you.

---

# 6. Banking Language System

The most important product decision. Every single word in Dryft — notifications, statements, onboarding, quests, widgets, cards — must pass through this vocabulary without exception. The moment a user reads "usage" instead of "expense," the spell breaks.

| Never Say | Always Say | Why |
|---|---|---|
| Screen Time | Expenses | Time spent = money spent |
| Apps | Merchants | You're a customer, not a user |
| Usage | Transactions | Every session is a financial act |
| Summary | Statement | Banking, not analytics |
| Goal | Budget | You set a limit, not a wish |
| Improvement | Savings | You recovered value |
| Habit | Recurring Subscription | Daily apps = standing orders |
| Reducing usage | Cutting budget | Financial discipline |
| Time wasted | Overspending | You went over your budget |
| Good usage | Investment | Time that returns value |
| Productivity score | Portfolio Health | Your intentionality ratio |
| App blocked | Merchant frozen | Your vault locked it |
| Used Instagram | Spent on Instagram | The core mental model shift |
| Staying up late | Late Night Tax | A financial consequence |
| Time recovered | Refund / Savings | You earned it back |

---

# 7. Notification System

User-controlled. Configured after the first daily statement — not during onboarding. Always available and adjustable in Settings.

| Type | Trigger | Example Copy |
|---|---|---|
| Transaction Receipt | Session over 20 min on one app | Instagram −4,320 Rifts (1h 12m). Balance: 39,140. |
| Balance Warning | Balance drops below 25% of day | 38% of your Rifts remain. Biggest expense so far: Instagram. |
| Late Night Tax | Phone used after 11 PM | Late Night Tax active. Spending now costs tomorrow's balance. |
| Daily Statement Ready | 11 PM every night | Your Daily Statement is ready. See where your Rifts went. |
| Weekly Wrap Ready | Sunday night | This week's wrap is ready. Your biggest expense might surprise you. |
| Quest Update | Mid-week progress check | Heist Update: Instagram 7,240/12,000. You're on track. |
| Quest Complete | Quest goal hit | Heist Complete. You saved 9,160 Rifts this week. |
| Dividend Earned | 3 days of reduced spending | Dividend: +3,200 Rifts added to your Savings. |
| Refund | Spent less than yesterday | You saved 2,400 Rifts today compared to yesterday. |
| Overvalued Alert | App spending spikes vs. average | Entertainment spending exceeded your daily average. |

**Tone rule: Never shame. Only inform. Every notification reads exactly like a banking notification — factual, brief, no emotion.**

---

# 8. Shareable Cards — The Viral Engine

Every statement automatically generates Instagram Story-sized shareable cards. These are Dryft's primary growth engine. Free users get cards with a Dryft watermark. Pro users get clean cards.

The watermark on free cards is passive marketing — every time a free user shares their wrap, Dryft's name travels with it.

## Card Types Generated Monthly

| Card Name | Example Content |
|---|---|
| Biggest Purchase | MY BIGGEST PURCHASE — Instagram — 182,440 Rifts (50h 42m) |
| Most Expensive Day | MOST EXPENSIVE DAY — Sunday — 24,820 Rifts |
| Cheapest Day | MY CHEAPEST DAY — Wednesday — Only 1,240 Rifts on Social Media |
| Longest Scroll | MY LONGEST SCROLL — 2h 47m 😭 |
| Monthly Spend | THIS MONTH I SPENT 47 HOURS ON INSTAGRAM |
| Late Night Tax | MY LATE NIGHT TAX — 14,300 Rifts |
| Monthly Savings | THIS MONTH I SAVED 9 HOURS compared to May |
| Spender Type | I AM A NIGHT TRADER — 60% of my spending is after 10 PM |
| Challenge Card | NEXT MONTH'S BUDGET: Instagram — 30,000 Rifts. Can you do it? |
| Community Rank | I spent less than 73% of Dryft users on Instagram this month |
| What You Could've Done | This month's Instagram time = 2 novels read. Or a flight to Dubai. |

---

# 9. Fun Mechanics

## 9.1 Spender Types

After 30 days of data, the app assigns a Spender Type — a financial personality. Shareable, relatable, funny. Updates as behaviour changes.

| Spender Type | Definition |
|---|---|
| The Night Trader | 60%+ of spending happens after 10 PM |
| The Loyal Investor | Opens the same 4 apps every single day without fail |
| The Impulse Buyer | Average session 47+ minutes. Never just checks quickly. |
| The Diversified Portfolio | No single app dominates. Time is well spread. |
| The Recovering Addict | Biggest expense down 40%+ month over month. |
| The Day Trader | Hundreds of micro-sessions. Always checking. |
| The Minimalist | Under 30,000 Rifts of screen time daily. |
| The Scholar | Learning apps consistently in top 3 merchants. |

---

## 9.2 Portfolio Health Score

A single number from 0–100 shown every morning. Calculated from three ratios:

- Learning + Productivity vs. Entertainment ratio
- Late night sessions (reduces score)
- Unlock count vs. session length (fewer, longer sessions = healthier)

No formula shown. Just the number and direction. Users want it to go up. This creates the daily check-in habit without asking for it.

```
Portfolio Health
Yesterday: 68 / 100
↑ 4 points from Tuesday
```

---

## 9.3 Dividends & Savings

When a user reduces spending on a category for 3 consecutive days, the app pays a Dividend — Rifts credited to their virtual Savings balance.

```
Dividend Earned
You spent 3,200 fewer Rifts on Instagram this week.
+3,200 Rifts credited to Savings.
```

Savings accumulate over time. End of month summary shows total Rifts recovered — framed as wealth gained, not discipline endured.

```
Your Savings this month: 47,300 Rifts
That's 13 hours you got back.
```

---

## 9.4 Financial Obituary

A yearly dark feature. Generated alongside the Yearly Wrap. Not a celebration — an honest accounting. The kind of thing people screenshot and post without prompting.

```
In Memoriam — 2026

You received 31,622,400 Rifts this year.

2,814,300 went to Instagram.
That's 89 days you will never get back.
They were spent mostly at night.
Mostly scrolling. Mostly alone.

The good news:
You saved 340,000 more Rifts than last year.

Rest well. 2027 starts fresh.
```

---

## 9.5 The Black Market

Anonymous weekly confessional. The app asks users to pick their top guilty merchant of the week. Results aggregated anonymously and shown to all users.

```
This week's most confessed purchase:
Instagram — 67% of users
YouTube — 18%
Twitter/X — 9%
Other — 6%
```

Purpose: removes shame by showing everyone overspends on the same things. Creates community without requiring a social graph or friends list.

---

## 9.6 "What You Could've Done" Card

After every weekly statement, one card reframes total time spent on the biggest expense as human alternatives. No guilt — just perspective.

> This week's Instagram time =
> 1 online course completed.
> Or 2 novels read.
> Or a return flight to Dubai. ✈️

---

## 9.7 Anonymous Community Benchmarking

Users see where they stand among all Dryft users — but nobody knows it's them. No leaderboards. No friend comparisons. Only anonymous percentiles.

- You spent less time on Instagram than 73% of Dryft users this month.
- Your unlock count is higher than 89% of users. Average: 94 unlocks/day.
- Your Portfolio Health is in the top 34% of Dryft users.

Free users see the percentage. Pro users see their full percentile rank.

---

# 10. Quest System

Every Monday morning, Dryft generates 3 personalised quests based on last week's data. Users pick 1 to accept. Rejecting all 3 unlocks 3 new options — once per week. Users can also decline all quests entirely.

Quests feel like missions, not reminders. The language is financial and purposeful.

## Quest Types

| Category | Examples |
|---|---|
| Spending Quests | The Heist (cut biggest expense), The Detox (zero on one app for 3 days), The Diet (reduce a category 20%), The Curfew (no social after 10 PM) |
| Earning Quests | The Scholar (hit a learning app daily), The Athlete (no phone 1hr after waking), The Reader (under 30,000 Rifts in a day), The Minimalist (under 20 unlocks) |
| Streak Quests | The Disciplined (beat yesterday 5 days running), The Compound (reduce Instagram every day this week), The Clean Sheet (no late night tax all week) |
| Surprise Quests | The Blackout (under 5,000 Rifts for one full day), The Audit (categorise all apps), The Ghost (only open 3 apps in a day) |

## Example Quest Card

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
WEEKLY MISSIONS — June 26
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
🕵️ THE HEIST
Spend under 12,000 Rifts on Instagram.
Last week: 19,420 Rifts
Reward: Heist Badge + 500 Savings Rifts

📈 THE INVESTOR
Spend 3,000+ Rifts on a Learning app.
Current weekly avg: 800 Rifts
Reward: Investor Streak

🌙 THE EARLY CLOSER
No phone after 11 PM for 4 of 7 nights.
Your late night tax last week: 8,200
Reward: Night Saver Badge
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[ Accept The Heist ]
[ Accept The Investor ]
[ Accept The Early Closer ]
[ Give me 3 new missions ]
```

## Quest Progress Notifications

```
🕵️ Heist Update
Instagram: 7,240 / 12,000
3 days left. You're in control.

⚠️ Heist at risk
Instagram: 10,840 / 12,000
Today is expensive. Tread carefully.
```

## Quest Rewards

- Badges displayed permanently on Profile
- Savings Rifts credited to virtual balance
- Spender Type evolves after 5 completed quests
- Streak multiplier — 3 weeks in a row earns a rare badge

---

# 11. Widget System

Widgets are the most important retention surface in Dryft. They keep the app present on the home screen — between the apps users are spending on. Every time someone reaches for Instagram, they see the widget first.

## Widget Types

| Widget | Size | Description |
|---|---|---|
| Balance Widget | 2×2 | Live draining balance with countdown and progress bar. The default widget. |
| Statement Widget | 4×2 | Today's top 3 transactions so far, with balance below. |
| Merchant Widget | 2×2 | Pin one specific merchant. Shows today vs. daily average. Perfect for active reduction. |
| Portfolio Health Widget | 2×2 | Just the score. Big number, direction arrow. Nothing else. |
| Quest Widget | 4×2 | Active quest name and live progress bar with days remaining. |
| Full Statement Widget | 4×4 | Complete mini daily statement. For power users. |
| Lock Screen Widget | Banner | Balance and a thin draining bar. One line. Visible every single unlock. |

## Widget Behaviour Rules

- Updates every 15 minutes (Android widget refresh limit)
- Tapping any widget opens directly to the relevant screen
- Dark and light versions auto-match phone theme
- Lock screen widget available on Android 13+

## The Lock Screen Widget

The most powerful touchpoint in the entire product. The moment a user reaches for their phone:

```
DRYFT  |  43,280 Rifts  |  ████░░░░
```

One line. Takes 0.3 seconds to read. Creates 0.3 seconds of awareness before they open whatever they were going to open. That's the whole product philosophy compressed into a widget.

---

# 12. Vault — App Blocking System

The Vault tier adds active control on top of passive awareness. Users set budgets and blocks per merchant. The override system is built entirely on the Savings economy — no real money ever involved.

## Blocking Types

| Block Type | Description |
|---|---|
| Merchant Budget | Daily or weekly Rift limit per app. Block triggers when limit is hit. |
| Scheduled Block (Standing Orders) | Block specific apps during specific time windows, automatically. |
| Cooling Off | After X continuous minutes on an app, a mandatory break timer activates. |
| Vault Mode | Nuclear option. Set in advance, cannot be undone during the window. |

## Strictness Levels

| Level | Behaviour |
|---|---|
| 1. Gentle Nudge | Notification only. App stays open. Fully ignorable. |
| 2. Speed Bump | Full-screen interstitial. Two choices: "5 more minutes" or "Close." Conscious friction. |
| 3. Hard Block | App completely inaccessible until midnight. No override button shown. |
| 4. Vault Mode | Locked at Android accessibility level. Scheduled in advance. Emergency override only. |

## Override System — Three Layers

No real money ever involved. Everything lives within the Rifts economy.

**Layer 1 — Savings Rifts**
Override costs 5,000 Savings Rifts. Feels earned and real. The primary override path.

**Layer 2 — Earn the Override**
If Savings are empty, a timed challenge appears:

```
Not enough Savings Rifts.

Earn an emergency override:
Stay off your phone for 2 hours
and 2,000 Rifts will be credited.

Or wait until midnight.
```

**Layer 3 — Borrow from Tomorrow**
If they truly cannot wait, borrow 5,000 Rifts from tomorrow's balance. Tomorrow starts depleted. The cost is real and carries forward.

```
Borrow 5,000 Rifts from tomorrow's balance.
Tomorrow you start with 81,400 instead of 86,400.
```

## Vault Mode Emergency Override

```
To override Vault Mode, type this phrase exactly:
"I am choosing to override my commitment"

Then wait 60 seconds.

The friction is the feature.
```

Nobody types that phrase and waits 60 seconds impulsively. Genuine emergencies can still get through.

## Standing Orders

Named exactly like banking standing orders. Set once, run automatically:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━
STANDING ORDERS

🌙 Night Mode
Block: Instagram, YouTube, Twitter
From: 11:00 PM  To: 7:00 AM
Every day          Active ●

📚 Focus Hours
Block: All Entertainment
From: 9:00 AM  To: 12:00 PM
Weekdays only      Active ●
━━━━━━━━━━━━━━━━━━━━━━━━━━
```

## Vault Dashboard

```
━━━━━━━━━━━━━━━━━━━━━━━━━━
VAULT

Active blocks: 3
Scheduled standing orders: 2
Merchant budgets set: 6

Overrides this week: 1
Overrides last week: 4
Trend: ↓ 75% fewer overrides

Most blocked merchant: Instagram
Longest clean streak: 4 days
━━━━━━━━━━━━━━━━━━━━━━━━━━
```

The override count trending down is one of the most satisfying stats in the entire product.

---

# 13. Onboarding Flow

6 screens. Under 60 seconds. Philosophy: pure anticipation. No fake data, no tricks. A beautiful promise that the app keeps tonight.

| Screen | Content |
|---|---|
| 1 — The Hook | No logo. No welcome. Just: "Every day you receive 86,400 Rifts. You've never counted them. Until now." CTA: Let's go. |
| 2 — The Reframe | "You track every rupee you spend. But you've never tracked the one thing more valuable than money." CTA: How? |
| 3 — The Concept | "Every second on your phone is a transaction. Every app is a merchant. Every night, a statement. Just like your bank. But for your life." CTA: I want this. |
| 4 — The Permission | Clean permission ask with privacy assurance. "Nothing leaves your phone. No account needed. No data sold. Ever." Android UsageStats permission granted here. |
| 5 — The Promise | "You're all set. Your first statement arrives tonight at 11 PM. Check back then. It might surprise you." CTA: Can't wait. |
| 6 — The Wait | Live wallet screen. Balance already counting down in real time. "Tracking started. First statement tonight." They can see it working immediately. |

## Day 1 Evening Notification

The most important notification in the app. Delivery of the promise made during onboarding.

```
📊 Your first statement is ready.
See where your Rifts went today.
```

## Post-First-Statement Notification Setup

After the user reads their first daily statement, Dryft prompts:

```
Want to stay updated as your Rifts
are spent throughout the day?

Choose what you'd like to hear about:
☐ Transaction receipts (long sessions)
☐ Balance warnings
☐ Daily statement ready
☐ Weekly wrap ready
☐ Quest updates
☐ Dividends and savings

[ Set my preferences ]  [ Keep current settings ]
```

Always editable in Settings.

## 14-Day Free Trial

All three tiers (Free, Pro, Vault) unlocked for 14 days, no card required. Conversion prompt appears after the first two weekly wraps are delivered — not before.

---

# 14. Monetisation

## Three Tiers

| Tier | Price | Who It's For |
|---|---|---|
| Free — The Observer | ₹0 forever | Everyone. Awareness layer. The hook. |
| Pro — The Analyst | ₹999/year | Users who want deep insight into patterns. |
| Vault — The Controller | ₹1,999/year | Users who want active control over spending. |

**Bundle: Pro + Vault together at ₹2,499/year (save ₹499).**

## Feature Breakdown by Tier

| Feature | Free | Pro | Vault |
|---|---|---|---|
| Live wallet & balance | ✓ | ✓ | ✓ |
| Daily statement | 7 days | Unlimited | Unlimited |
| Weekly wrap | Last 4 weeks | Full history | Full history |
| Monthly wrap | ✗ | ✓ | ✓ |
| Yearly wrap | ✗ | ✓ | ✓ |
| Financial Obituary | ✗ | ✓ | ✓ |
| Merchant profiles | Top 5 only | All merchants, full history | All merchants, full history |
| Portfolio Health Score | Today only | Full history + trend | Full history + trend |
| Spender Type | ✗ | ✓ with evolution | ✓ with evolution |
| Quests | 1 active at a time | 3 simultaneous | 3 simultaneous |
| Widgets | Balance + Lock Screen | All 6 types | All 6 types |
| Anonymous benchmarking | Percentage only | Full percentile rank | Full percentile rank |
| Shareable cards | With watermark | Clean, no watermark | Clean, no watermark |
| Custom categories | ✗ | ✓ | ✓ |
| App blocking / Vault | ✗ | ✗ | ✓ |
| Standing orders | ✗ | ✗ | ✓ |
| Vault dashboard | ✗ | ✗ | ✓ |
| Cooling off periods | ✗ | ✗ | ✓ |
| 14-day free trial | All tiers | All tiers | All tiers |

---

# 15. Growth Strategy

## Primary Engine — Shareable Cards

The viral loop is built into the product. Monthly cards are designed to be posted. The most shareable cards are personal, surprising, and slightly uncomfortable.

- "I spent 47 hours on Instagram this month" — people post this
- "My Late Night Tax: 14,300 Rifts" — people relate and share
- "MY LONGEST SCROLL — 2h 47m 😭" — universally relatable
- Challenge Cards — social commitment devices that drive installs

## Secondary Engine — Spender Types

"I'm a Night Trader" travels. People tag friends who are Night Traders. Friends install to find their own type.

## The Challenge Card Mechanic

Monthly challenge cards turn statements into social commitment devices:

```
NEXT MONTH'S BUDGET:
Instagram — 30,000 Rifts
(Down from 81,240 this month)
Can you do it?
```

User posts it. Friends react. Some install the app to track their own. Passive viewers become active users.

## Retention Mechanics

| Mechanic | Retention Purpose |
|---|---|
| Daily statement at 11 PM | Daily reason to open the app |
| Portfolio Health Score | Daily check-in habit |
| Weekly quests | Mid-week re-engagement |
| Monthly wrap | Monthly emotional moment |
| Yearly wrap | Annual event users plan around |
| Financial Obituary | Yearly viral moment |
| Savings balance growing | Progress feels tangible |
| Spender Type evolution | Identity investment over time |
| Lock screen widget | Constant presence without opening |

---

# 16. Decisions Parked for Later

| Decision | Status |
|---|---|
| Currency symbol for Rifts | To be designed alongside visual identity |
| Visual design language | To be decided with actual mockups, not words |
| Exact Portfolio Health Score formula | To be refined during development |
| App Store primary category | Finance or Productivity — TBD |
| Pricing for non-INR regions | Localisation in Phase 2 (iOS) |
| Technical data source | UsageStatsManager vs. Accessibility Service — engineering decision |
| Currency name final confirmation | Rifts — provisionally locked, confirm before launch |

---

# 17. Success Metric

The product is successful when users begin describing their time using financial language without being prompted.

> "I spent too much on Instagram today."
> instead of
> "I used Instagram too much."

That shift in mental model is the core hypothesis. When users say "spent" instead of "used," Dryft has won.

## Secondary Success Metrics

- D7 retention above 40%
- Monthly wrap cards shared per active user
- Pro conversion rate after 14-day free trial
- Week 4 Portfolio Health Score vs. Week 1 (are users actually improving?)
- Vault override count decreasing over time per user

---

# 18. What Dryft Is Not

These guardrails are as important as the features.

- Not a productivity app. Never use the word productive in the product.
- Not a shaming app. No red alerts, no angry language, no guilt trips.
- Not a habit tracker. Habits are Recurring Subscriptions.
- Not a screen time app with a different skin. The language system is the product.
- Not a social network. Anonymous benchmarking only. No profiles, no feeds, no follows.
- Not a real money product. Rifts are virtual. Savings are virtual. No payment flows inside the blocking system.

---

*DRYFT — Product Document v1.0 — June 2026*
*Your time is drifting. Now you can see it.*
