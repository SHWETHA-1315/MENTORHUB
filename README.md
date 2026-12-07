# MentorHub

MentorHub is a responsive, installable web app prototype for turning a personal goal into a practical learning and progress plan.

## Start the app

Open `index.html` in a browser. No build tools or packages are required. To install the PWA or use offline caching, serve the folder over HTTPS or from `localhost`.

## Main flow

1. **Sign in:** The Google button opens a local demo session. Real Google OAuth is not configured.
2. **Set up your profile:** Choose student, teacher, employee, or independent learner; enter yearly school/college fees, goal costs, savings, your daily routine and travel, available weekly hours, learning styles, and interests. The setup is a step-by-step wizard with Back and Skip controls. Answers can be edited later.
3. **Set your goal:** Describe the dream and choose a target timeline.
4. **Follow the roadmap:** View the full year plan, a selected year, semester, month, or today's steps. Marking an action complete updates the dashboard and milestone progress.
5. **Learn:** Search YouTube by topic, paste captions/transcript for a study summary, use browser speech playback, and ask for an interest-based explanation.
6. **Review progress:** Use the performance coach, supportive daily check-in, educational milestone rewards, resource planner, opportunity search links, goal-alignment estimate, and digital-twin scenarios.

## What works in this prototype

- Profile, goal, schedule, learning preferences, interests, completed steps, chat, and check-ins persist in this browser with `localStorage`.
- The roadmap changes to reflect the selected goal and timeline. Year, semester, month, and day views share the same plan structure.
- Schedule tasks can be added and completed; a basic milestone ladder brightens grey stars as recorded actions accumulate.
- The planner shows transparent savings arithmetic using the user's current estimates. Scholarship and opportunity panels link to external searches so users can check current information.
- Goal alignment and digital-twin scenario cards expose their inputs and simple rules. These are illustrative planning estimates, not validated predictions.
- The app includes a web app manifest and a small static-file service worker for install/offline shell support when hosted.

## Services needed for a production release

This repository is a front-end prototype. The following require a secure backend and service configuration:

- Real Google sign-in and account syncing.
- AI-generated, source-grounded roadmaps, schedules, summaries, chat, performance coaching, and daily notifications. The current roadmap and tutor are local preview logic; the study summary uses text pasted by the user. Automatic YouTube subtitle retrieval is not connected.
- A verified live opportunities and scholarships feed, including current deadlines and eligibility.
- A validated digital-twin model. The current scenario estimator is transparent but not scientifically validated.
- Privacy controls, encrypted storage, consent, backups, and account deletion. Demo data is stored only in the browser's local storage.

Do not put AI, OAuth, or third-party API secrets in browser code. Configure secrets on the backend before connecting live providers.
