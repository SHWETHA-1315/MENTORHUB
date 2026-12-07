package com.mentorhub.app;

import android.app.Activity;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.Locale;

@SuppressLint("SetTextI18n")
public class MainActivity extends Activity {
    private static final int INK = Color.rgb(34, 38, 58);
    private static final int MUTED = Color.rgb(119, 125, 145);
    private static final int PURPLE = Color.rgb(99, 87, 217);
    private static final int BG = Color.rgb(246, 247, 251);
    private static final int LINE = Color.rgb(232, 234, 242);
    private static final int GREEN = Color.rgb(37, 167, 122);
    private SharedPreferences prefs;
    private LinearLayout root;
    private String page = "home";
    private String roadmapMode = "Year";
    private TextToSpeech tts;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("mentorhub_profile", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        tts = new TextToSpeech(this, status -> { if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.forLanguageTag("en-IN")); });
        showEntry();
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    private void showEntry() {
        if (!prefs.getBoolean("signedIn", false)) showLogin();
        else if (!prefs.getBoolean("profileDone", false)) showWizard();
        else if (!prefs.getBoolean("goalDone", false)) showGoalSetup();
        else showDashboard(page);
    }

    private void installRoot() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);
    }

    private void showLogin() {
        installRoot();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        LinearLayout body = column();
        body.setPadding(dp(23), dp(24), dp(23), dp(26));
        scroll.addView(body);

        LinearLayout brandRow = row();
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("m", 21, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(PURPLE, 12));
        brandRow.addView(mark, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView logo = text("mentorhub", 20, INK, true);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(-2, -2);
        logoLp.setMargins(dp(10), 0, 0, 0);
        brandRow.addView(logo, logoLp);
        body.addView(brandRow);
        body.addView(space(38));

        addText(body, "YOUR JOURNEY, YOUR PACE", 10, PURPLE, 4, 0, 0, 7, true);
        addText(body, "Your dream\ndeserves a real plan.", 31, INK, 4, 0, 0, 8, true);
        TextView intro = text("A calm, practical mentor for the goals you care about — built around your time, interests and budget.", 14, MUTED, false);
        intro.setLineSpacing(dp(3), 1f);
        body.addView(intro);
        body.addView(space(26));

        LinearLayout journey = card(body, "One clear step at a time.", "Personal roadmap  ·  Daily rhythm  ·  Real progress");
        addText(journey, "YOUR NEXT CHAPTER", 9, MUTED, 5, 0, 0, 4, true);
        LinearLayout stages = row();
        stages.setGravity(Gravity.CENTER_VERTICAL);
        stages.setPadding(0, dp(8), 0, dp(5));
        String[] labels = {"Discover", "Plan", "Grow"};
        for (int i = 0; i < labels.length; i++) {
            LinearLayout stage = column();
            stage.setGravity(Gravity.CENTER);
            TextView dot = text(i == 0 ? "1" : String.valueOf(i + 1), 11, i == 0 ? Color.WHITE : PURPLE, true);
            dot.setGravity(Gravity.CENTER);
            dot.setBackground(round(i == 0 ? PURPLE : 0xFFEFEDFF, 30));
            stage.addView(dot, new LinearLayout.LayoutParams(dp(30), dp(30)));
            addText(stage, labels[i], 10, MUTED, 5, 0, 0, 0);
            stages.addView(stage, new LinearLayout.LayoutParams(0, -2, 1));
        }
        journey.addView(stages);
        body.addView(space(22));
        addButton(body, "Continue with Google · Demo", true, () -> {
            prefs.edit().putBoolean("signedIn", true).putString("name", prefs.getString("name", "Vishnu")).apply();
            showEntry();
        });
        addText(body, "Demo sign-in keeps your progress on this device. Real Google authentication is not connected yet.", 10, MUTED, 10, 5, 5, 0);
        body.addView(space(15));
        TextView privacy = text("A mentor in your corner, from day one.", 12, PURPLE, true);
        privacy.setGravity(Gravity.CENTER);
        body.addView(privacy);
    }

    private void showWizard() {
        installRoot();
        int step = prefs.getInt("setupStep", 0);
        LinearLayout top = column();
        top.setPadding(dp(19), dp(18), dp(19), dp(8));
        root.addView(top);
        TextView brand = text("m  mentorhub", 17, INK, true);
        top.addView(brand);
        addText(top, "PROFILE SETUP  ·  " + (step + 1) + " OF 5", 9, MUTED, 14, 0, 0, 0);
        LinearLayout progress = row();
        progress.setPadding(0, dp(10), 0, dp(3));
        for (int i = 0; i < 5; i++) {
            View bar = new View(this);
            bar.setBackground(round(i <= step ? PURPLE : 0xFFE9EAF1, 5));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(4), 1);
            lp.setMargins(dp(2), 0, dp(2), 0);
            progress.addView(bar, lp);
        }
        top.addView(progress);
        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout body = column();
        body.setPadding(dp(19), dp(9), dp(19), dp(12));
        scroll.addView(body);
        switch (step) {
            case 0: stepIdentity(body); break;
            case 1: stepFinances(body); break;
            case 2: stepRoutine(body); break;
            case 3: stepLearning(body); break;
            default: stepInterests(body); break;
        }
        LinearLayout actions = row();
        actions.setPadding(dp(19), dp(10), dp(19), dp(17));
        root.addView(actions);
        Button back = button("← Back", false);
        back.setEnabled(step > 0);
        actions.addView(back, new LinearLayout.LayoutParams(0, dp(48), 1));
        back.setOnClickListener(v -> { if (step > 0) { prefs.edit().putInt("setupStep", step - 1).apply(); showWizard(); } });
        Button next = button(step == 4 ? "Finish profile  →" : "Continue  →", true);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, dp(48), 1);
        nlp.setMargins(dp(9), 0, 0, 0);
        actions.addView(next, nlp);
        next.setOnClickListener(v -> {
            if (step < 4) { prefs.edit().putInt("setupStep", step + 1).apply(); showWizard(); }
            else { prefs.edit().putBoolean("profileDone", true).apply(); showGoalSetup(); }
        });
    }

    private void stepIdentity(LinearLayout body) {
        addHeading(body, "Where are you right now?", "Tell us what your day looks like so we can plan around it.");
        input(body, "Your name", "Name", "name", InputType.TYPE_CLASS_TEXT);
        addText(body, "Choose the role that fits you", 11, INK, 12, 0, 7, 0);
        String[] roles = {"Student", "Teacher", "Employee", "Independent learner"};
        for (int i = 0; i < roles.length; i += 2) {
            LinearLayout r = row();
            body.addView(r);
            for (int j = i; j < i + 2; j++) {
                String role = roles[j];
                Button b = button(role, role.equals(prefs.getString("role", "Student")));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1);
                lp.setMargins(0, dp(3), dp(7), dp(3));
                r.addView(b, lp);
                b.setOnClickListener(v -> { prefs.edit().putString("role", role).apply(); showWizard(); });
            }
        }
        input(body, "Course or profession", "e.g. Mechanical Engineering", "course", InputType.TYPE_CLASS_TEXT);
        input(body, "Current year / experience", "e.g. 1st year", "studyYear", InputType.TYPE_CLASS_TEXT);
    }

    private void stepFinances(LinearLayout body) {
        addHeading(body, "What resources can you put toward your goal?", "Enter yearly school or college fees and the full amount you expect your goal to need.");
        input(body, "School fees per year (₹)", "0", "schoolFee", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "College / university fees per year (₹)", "0", "collegeFee", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Courses, exams & certificates (₹)", "0", "courseCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Tools, laptop & materials (₹)", "0", "toolsCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Other goal-related costs (₹)", "0", "otherCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Total amount for your goal (₹)", "e.g. 250000", "goalCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "How much have you already saved? (₹)", "0", "savings", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        addHint(body, "Student? Enter your yearly school or college fee, then the complete estimated amount for your goal. You can edit these numbers later.");
    }

    private void stepRoutine(LinearLayout body) {
        addHeading(body, "When can you make time for this?", "We plan around your real day, including classes, work, and travel.");
        addHint(body, "Example: a school student may be in class from 9 AM–4 PM, travel 1 hour each way, and have 1–2 flexible hours in the evening.");
        input(body, "Classes / work routine", "e.g. 9:00 AM–4:00 PM", "routine", InputType.TYPE_CLASS_TEXT);
        input(body, "Daily travel time (total hours)", "e.g. 2", "travelHours", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Focused goal time per week (hours)", "e.g. 8", "weeklyHours", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(body, "Best time to focus", "e.g. Evening", "bestTime", InputType.TYPE_CLASS_TEXT);
    }

    private void stepLearning(LinearLayout body) {
        addHeading(body, "How do you learn best?", "Choose all the styles you want MentorHub to use.");
        check(body, "Fast reader", "learning_reader");
        check(body, "Listen and understand", "learning_listen");
        check(body, "Analyze and apply", "learning_analyze");
        check(body, "Hands-on practice", "learning_practical");
        addHint(body, "No single style defines you. You can change these preferences any time.");
    }

    private void stepInterests(LinearLayout body) {
        addHeading(body, "What do you enjoy beyond academics?", "Your hobbies can make learning explanations feel more familiar.");
        check(body, "Sports", "interest_sports");
        check(body, "Chess and strategy", "interest_chess");
        check(body, "Cars and engineering", "interest_cars");
        check(body, "Music", "interest_music");
        check(body, "Art and design", "interest_art");
        check(body, "Gaming", "interest_gaming");
        check(body, "Nature and science", "interest_science");
        input(body, "Other hobbies or interests", "e.g. repairing bikes, drawing", "hobbies", InputType.TYPE_CLASS_TEXT);
    }

    private void showGoalSetup() {
        installRoot();
        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout body = column();
        body.setPadding(dp(20), dp(28), dp(20), dp(20));
        scroll.addView(body);
        TextView brand = text("m  mentorhub", 18, INK, true);
        body.addView(brand);
        addText(body, "YOUR GOAL", 9, PURPLE, 14, 0, 0, 0);
        addHeading(body, "What is your goal or dream?", "Be specific. Include the role, skill, or outcome you want to reach.");
        input(body, "My goal", "e.g. Become an automotive R&D engineer and work on EVs", "goal", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input(body, "Target timeline (years)", "4", "targetYears", InputType.TYPE_CLASS_NUMBER);
        addHint(body, "Your first roadmap is a planning draft based on the goal, timeline, and profile you shared. Review major education or money decisions with a qualified person.");
        Button edit = button("← Edit profile answers", false);
        body.addView(edit, fullHeight(46));
        edit.setOnClickListener(v -> { prefs.edit().putInt("setupStep", 4).putBoolean("profileDone", false).apply(); showWizard(); });
        Button create = button("Create my roadmap  ✦", true);
        LinearLayout.LayoutParams cp = fullHeight(50); cp.topMargin = dp(10); body.addView(create, cp);
        create.setOnClickListener(v -> {
            if (prefs.getString("goal", "").trim().isEmpty()) { toast("Enter your goal first."); return; }
            prefs.edit().putBoolean("goalDone", true).apply(); page = "home"; showDashboard(page);
        });
    }

    private void showDashboard(String selectedPage) {
        page = selectedPage;
        installRoot();

        LinearLayout top = row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(10), dp(20), dp(7));
        root.addView(top, new LinearLayout.LayoutParams(-1, dp(68)));
        if (selectedPage.equals("home")) {
            LinearLayout greeting = column();
            TextView title = text("Good evening, " + prefs.getString("name", "Vishnu"), 17, INK, true);
            greeting.addView(title);
            TextView sub = text("Small steps add up.", 11, MUTED, false);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
            slp.topMargin = dp(2);
            greeting.addView(sub, slp);
            top.addView(greeting, new LinearLayout.LayoutParams(0, -2, 1));
        } else {
            TextView brand = text("m", 18, Color.WHITE, true);
            brand.setGravity(Gravity.CENTER);
            brand.setBackground(round(PURPLE, 12));
            top.addView(brand, new LinearLayout.LayoutParams(dp(36), dp(36)));
            TextView title = text(pageTitle(selectedPage), 15, INK, true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1);
            tlp.setMargins(dp(10), 0, 0, 0);
            top.addView(title, tlp);
        }
        TextView avatar = text(initials(prefs.getString("name", "V")), 12, PURPLE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(0xFFEFEDFF, 30));
        top.addView(avatar, new LinearLayout.LayoutParams(dp(40), dp(40)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout content = column();
        content.setPadding(dp(19), dp(4), dp(19), dp(16));
        scroll.addView(content);
        renderPage(selectedPage, content);

        LinearLayout nav = row();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(8), dp(7), dp(8), dp(7));
        nav.setBackground(round(Color.WHITE, 18, LINE));
        nav.setElevation(dp(2));
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(-1, dp(62));
        navLp.setMargins(dp(15), dp(4), dp(15), dp(9));
        root.addView(nav, navLp);
        String[] labels = {"Home", "Roadmap", "Learn", "Coach", "More"};
        String[] pages = {"home", "roadmap", "learning", "coach", "more"};
        for (int i = 0; i < labels.length; i++) {
            final String dest = pages[i];
            boolean active = selectedPage.equals(dest)
                    || ((selectedPage.equals("companion") || selectedPage.equals("profile")
                    || selectedPage.equals("rewards") || selectedPage.equals("planner")
                    || selectedPage.equals("opportunities") || selectedPage.equals("prediction")
                    || selectedPage.equals("twin")) && dest.equals("more"));
            Button b = button(labels[i], active);
            b.setTextSize(9);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(2), 0, dp(2), 0);
            nav.addView(b, new LinearLayout.LayoutParams(0, dp(43), 1));
            b.setOnClickListener(v -> showDashboard(dest));
        }
    }

    private String pageTitle(String p) {
        switch (p) {
            case "roadmap": return "My roadmap";
            case "learning": return "Learning studio";
            case "coach": return "Performance coach";
            case "more": return "More for your journey";
            case "companion": return "Mentor companion";
            case "rewards": return "Rewards & milestones";
            case "planner": return "Resource planner";
            case "opportunities": return "Opportunity center";
            case "prediction": return "Goal prediction";
            case "twin": return "Learning digital twin";
            case "profile": return "My profile";
            default: return "Overview";
        }
    }

    private void renderPage(String selected, LinearLayout content) {
        switch (selected) {
            case "roadmap": renderRoadmap(content); break;
            case "learning": renderLearning(content); break;
            case "coach": renderCoach(content); break;
            case "more": renderMore(content); break;
            case "companion": renderCompanion(content); break;
            case "rewards": renderRewards(content); break;
            case "planner": renderPlanner(content); break;
            case "opportunities": renderOpportunities(content); break;
            case "prediction": renderPrediction(content); break;
            case "twin": renderTwin(content); break;
            case "profile": renderProfile(content); break;
            default: renderHome(content); break;
        }
    }

    private void renderHome(LinearLayout c) {
        addText(c, "YOUR NORTH STAR", 9, 0xFFD8D4FF, 9, 1, 1, 5, true);
        LinearLayout hero = column();
        hero.setPadding(dp(19), dp(18), dp(19), dp(17));
        hero.setBackground(round(PURPLE, 22));
        LinearLayout.LayoutParams heroLp = fullHeight(-2);
        heroLp.setMargins(0, dp(2), 0, dp(10));
        c.addView(hero, heroLp);
        TextView goal = text(prefs.getString("goal", "Your goal"), 21, Color.WHITE, true);
        goal.setLineSpacing(dp(2), 1f);
        hero.addView(goal);
        addText(hero, prefs.getString("targetYears", "4") + "-year roadmap  ·  Built around your real routine", 11, 0xFFD8D4FF, 8, 0, 0, 0);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(Math.min(95, 31 + doneCount() * 3));
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF978FE8));
        LinearLayout.LayoutParams progressLp = fullHeight(dp(8));
        progressLp.topMargin = dp(13);
        hero.addView(progress, progressLp);
        LinearLayout progressInfo = row();
        progressInfo.setGravity(Gravity.CENTER_VERTICAL);
        progressInfo.setPadding(0, dp(7), 0, 0);
        progressInfo.addView(text("Roadmap progress", 10, 0xFFD8D4FF, false), new LinearLayout.LayoutParams(0, -2, 1));
        TextView percent = text(Math.min(95, 31 + doneCount() * 3) + "%", 11, Color.WHITE, true);
        progressInfo.addView(percent);
        hero.addView(progressInfo);
        addButton(hero, "Open my roadmap  →", true, () -> showDashboard("roadmap"));
        hero.getChildAt(hero.getChildCount() - 1).setBackground(round(Color.WHITE, 13));
        ((Button) hero.getChildAt(hero.getChildCount() - 1)).setTextColor(PURPLE);

        addText(c, "Today, at your pace", 16, INK, 4, 1, 0, 3, true);
        LinearLayout daily = card(c, "6:30 PM  ·  35 MIN", "A short, focused session that fits after your classes and travel.");
        addText(daily, "Practice one skill for " + shortGoal(), 14, INK, 7, 0, 0, 4, true);
        addTaskCheck(daily, "Practice for 30 focused minutes", "task_learn");
        addTaskCheck(daily, "Review one lesson and write a question", "task_review");
        addTaskCheck(daily, "Take one small step toward your next milestone", "task_action");

        LinearLayout milestone = card(c, "✦  " + currentLevel(), doneCount() + " actions recorded  ·  " + Math.min(100, doneCount() * 20) + "% to the next milestone");
        addText(milestone, "Your star grows with steady effort.", 10, MUTED, 4, 0, 0, 0);

        LinearLayout mentor = card(c, "A good next step", motivation());
        addButton(mentor, "Talk it through  →", false, () -> showDashboard("companion"));

        LinearLayout modules = card(c, "Keep building your plan", "Your other MentorHub tools are ready when you need them.");
        addButton(modules, "Resource planner", false, () -> showDashboard("planner"));
        addButton(modules, "Find opportunities", false, () -> showDashboard("opportunities"));
        addButton(modules, "Goal progress & prediction", false, () -> showDashboard("prediction"));
        addButton(modules, "Explore all modules", false, () -> showDashboard("more"));
    }

    private void renderMore(LinearLayout c) {
        addHeading(c, "All your tools", "Open a MentorHub module.");
        addModuleTile(c, "Mentor companion", "Daily motivation shaped around your interests", "companion");
        addModuleTile(c, "Rewards & milestones", "Educational rewards for steady effort", "rewards");
        addModuleTile(c, "Resource planner", "Costs, savings, and scholarship searches", "planner");
        addModuleTile(c, "Opportunity center", "Internships, hackathons, and practice projects", "opportunities");
        addModuleTile(c, "Goal prediction", "Explainable progress-alignment estimate", "prediction");
        addModuleTile(c, "Learning digital twin", "Compare different time and consistency scenarios", "twin");
        addModuleTile(c, "My profile", "Edit your schedule, interests, and goal costs", "profile");
    }

    private void renderRoadmap(LinearLayout c) {
        addHeading(c, "Your " + prefs.getString("targetYears", "4") + "-year roadmap", "A practical plan built from your goal, current year and available time.");
        LinearLayout scale = row();
        scale.setPadding(dp(4), dp(4), dp(4), dp(4));
        scale.setBackground(round(Color.WHITE, 14, LINE));
        c.addView(scale, fullHeight(dp(42)));
        for (String mode : new String[]{"Year", "Semester", "Month", "Today"}) {
            Button b = button(mode, roadmapMode.equals(mode));
            b.setTextSize(10);
            b.setPadding(dp(2), 0, dp(2), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1);
            lp.setMargins(dp(2), 0, dp(2), 0);
            scale.addView(b, lp);
            b.setOnClickListener(v -> { roadmapMode = mode; showDashboard("roadmap"); });
        }

        int years = Math.max(1, Math.min(8, parseInt(prefs.getString("targetYears", "4"), 4)));
        int shown = roadmapMode.equals("Year") ? years : 1;
        for (int y = 1; y <= shown; y++) {
            final int year = y;
            LinearLayout yearCard = card(c, "YEAR " + y + "  ·  " + stageName(y, years),
                    roadmapMode.equals("Year") ? stageDescription(y, years) : "A closer view of your " + roadmapMode.toLowerCase(Locale.ROOT) + " actions.");
            if (roadmapMode.equals("Year")) {
                addText(yearCard, y == 1 ? "FOUNDATION  ·  CURRENT FOCUS" : "PLANNED MILESTONE", 9, y == 1 ? GREEN : PURPLE, 8, 0, 0, 2, true);
                addTaskCheck(yearCard, "Study a core topic related to " + shortGoal(), "roadmap_y" + year + "_learn");
                addTaskCheck(yearCard, "Complete one practical project or exercise", "roadmap_y" + year + "_build");
                addTaskCheck(yearCard, "Ask a teacher, peer, or mentor for feedback", "roadmap_y" + year + "_feedback");
                addTaskCheck(yearCard, "Review and adjust your plan this term", "roadmap_y" + year + "_review");
            } else if (roadmapMode.equals("Semester")) {
                addText(yearCard, "SEMESTER " + ((doneCount() % 2) + 1) + "  ·  IN PROGRESS", 9, GREEN, 8, 0, 0, 3, true);
                addTaskCheck(yearCard, "Study core subjects and ask for feedback", "roadmap_sem_" + year);
                addTaskCheck(yearCard, "Complete a practical project linked to your goal", "roadmap_project_" + year);
            } else if (roadmapMode.equals("Month")) {
                addText(yearCard, "THIS MONTH  ·  CURRENT FOCUS", 9, GREEN, 8, 0, 0, 3, true);
                addTaskCheck(yearCard, "Choose one skill to practice this month", "roadmap_month_skill_" + year);
                addTaskCheck(yearCard, "Create one small piece of work and review it", "roadmap_month_review_" + year);
            } else {
                addText(yearCard, "TODAY  ·  25 MIN FOCUS", 9, GREEN, 8, 0, 0, 3, true);
                addTaskCheck(yearCard, "Complete one focused learning session", "roadmap_today_focus");
                addTaskCheck(yearCard, "Write one takeaway and one question", "roadmap_today_reflect");
            }
        }
        LinearLayout why = card(c, "Why this plan fits", "The roadmap uses your stated routine, learning styles, goal, and timeline. It is a planning draft, not a guarantee.");
        addText(why, "Routine: " + prefs.getString("routine", "not set") + "  ·  Travel: " + prefs.getString("travelHours", "0") + " h/day", 10, MUTED, 6, 0, 0, 0);
    }

    private String stageName(int y, int years) {
        int phase = Math.min(3, (y - 1) * 4 / Math.max(1, years));
        return new String[]{"Build foundations", "Explore and practice", "Build proof of skill", "Prepare for the next step"}[phase];
    }

    private String stageDescription(int y, int years) {
        int phase = Math.min(3, (y - 1) * 4 / Math.max(1, years));
        return new String[]{"Strengthen core knowledge, study routines, and communication.", "Explore tools and complete guided practice connected to your goal.", "Create projects, collect feedback, and build a record of your work.", "Review requirements, refine your portfolio, and prepare for suitable opportunities."}[phase];
    }

    private void renderLearning(LinearLayout c) {
        addHeading(c, "Learn it your way.", "A short lesson, a clear summary, and a mentor to ask.");
        LinearLayout video = column();
        video.setPadding(dp(16), dp(16), dp(16), dp(16));
        video.setBackground(round(0xFF292E48, 20));
        LinearLayout.LayoutParams videoLp = fullHeight(-2);
        videoLp.setMargins(0, dp(5), 0, dp(8));
        c.addView(video, videoLp);
        addText(video, "TODAY'S TOPIC", 9, 0xFFB6B0FF, 0, 0, 0, 5, true);
        EditText topic = input(video, "Topic", "e.g. orthographic projection", "learningTopic", InputType.TYPE_CLASS_TEXT);
        topic.setBackground(round(0xFFFFFFFF, 10, 0xFF454B68));
        addText(video, "Suggested lesson · Beginner friendly", 10, 0xFFD6D8E5, 7, 0, 0, 4);
        addButton(video, "Search YouTube lessons  ↗", true, () -> {
            String q = topic.getText().toString().trim();
            if (!q.isEmpty()) openUrl("https://www.youtube.com/results?search_query=" + Uri.encode(q + " explained lesson"));
            else toast("Enter a topic first.");
        });

        LinearLayout tabs = row();
        tabs.setPadding(dp(7), dp(4), dp(7), dp(4));
        tabs.setBackground(round(Color.WHITE, 13, LINE));
        c.addView(tabs, fullHeight(dp(40)));
        String[] tabLabels = {"Video", "Summary", "Listen", "Ask AI"};
        for (int i = 0; i < tabLabels.length; i++) {
            TextView tab = text(tabLabels[i], 10, i == 1 ? PURPLE : MUTED, i == 1);
            tab.setGravity(Gravity.CENTER);
            if (i == 1) tab.setBackground(round(0xFFEFEDFF, 9));
            tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(31), 1));
        }

        LinearLayout transcriptCard = card(c, "A 2D view of a 3D object", "Paste a video's captions or your notes to create a simple study summary.");
        addText(transcriptCard, "IN SIMPLE WORDS", 9, PURPLE, 5, 0, 0, 3, true);
        EditText transcript = input(transcriptCard, "Video captions / notes", "Paste subtitles or notes here…", "transcript", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        TextView summary = text(prefs.getString("summary", "Front, top and side views explain an object clearly. Each view keeps measurements in scale so another person can make the same part."), 12, MUTED, false);
        summary.setLineSpacing(dp(2), 1f);
        summary.setPadding(0, dp(8), 0, dp(5));
        transcriptCard.addView(summary);
        addText(transcriptCard, "REAL-LIFE EXAMPLE", 9, PURPLE, 9, 0, 0, 3, true);
        addText(transcriptCard, "Imagine drawing a car from the front, side and top — each view reveals a different detail.", 11, INK, 0, 0, 0, 2, true);
        addButton(transcriptCard, "Make a simple summary", false, () -> {
            String s = makeSummary(transcript.getText().toString());
            if (s.isEmpty()) { toast("Paste a few captions or notes first."); return; }
            prefs.edit().putString("summary", s).apply();
            summary.setText(s);
            summary.setTextColor(INK);
        });
        addButton(transcriptCard, "Listen to summary  ▶", true, () -> {
            String s = prefs.getString("summary", "");
            if (s.isEmpty()) toast("Create a summary first.");
            else if (tts != null) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "mentorhub-summary");
        });

        LinearLayout chat = card(c, "Ask your AI mentor", "Your interests help make explanations familiar. This preview uses a local sample response.");
        EditText question = input(chat, "Your question", "What part feels unclear?", "", InputType.TYPE_CLASS_TEXT);
        TextView answer = text("Try asking for an example connected to " + firstInterest() + ".", 11, MUTED, false);
        answer.setPadding(0, dp(7), 0, dp(3));
        chat.addView(answer);
        addButton(chat, "Explain simply", true, () -> answer.setText(localExplanation(question.getText().toString())));
    }

    private void renderCoach(LinearLayout c) {
        addHeading(c, "Your performance coach", "Honest, useful feedback based on the tasks you record.");
        LinearLayout tasks = card(c, "Today’s schedule", "Plan for your available time; adjust it when your day changes.");
        addTaskCheck(tasks, "30 focused minutes on " + shortGoal(), "task_learn");
        addTaskCheck(tasks, "Review one lesson and write a question", "task_review");
        addTaskCheck(tasks, "Take one small action toward the next milestone", "task_action");
        EditText custom = input(tasks, "Add a practical task", "e.g. Practice one CAD sketch", "customTask", InputType.TYPE_CLASS_TEXT);
        addButton(tasks, "Save task", false, () -> {
            String t = custom.getText().toString().trim();
            if (t.isEmpty()) toast("Write a task first."); else { prefs.edit().putString("customTask", t).putBoolean("customTaskDone", false).apply(); showDashboard("coach"); }
        });
        if (!prefs.getString("customTask", "").isEmpty()) addTaskCheck(tasks, prefs.getString("customTask", ""), "customTaskDone");
        int completed = doneCount();
        LinearLayout feedback = card(c, "Mentor feedback", completed == 0
                ? "No tasks recorded yet. Start with the smallest step, even for 15 minutes. If today is full, move one task to another day."
                : "You have logged " + completed + " actions. Keep the remaining work realistic; consistency matters more than an overloaded schedule.");
        addText(feedback, "Feedback is direct and supportive. It is not a grade or a judgment of you.", 10, MUTED, 8, 0, 0, 0);
    }

    private void renderCompanion(LinearLayout c) {
        addHeading(c, "A supportive check-in", "Choose how you feel. Your interests help shape a familiar reminder.");
        LinearLayout moods = card(c, "How are you feeling about your goal today?", "Your answer stays on this device in this preview.");
        String[] moodOptions = {"Focused", "Stressed", "Low on motivation", "Tired", "Doing okay"};
        for (String mood : moodOptions) {
            Button b = button(mood, mood.equals(prefs.getString("mood", "")));
            moods.addView(b, fullHeight(42));
            b.setOnClickListener(v -> { prefs.edit().putString("mood", mood).apply(); showDashboard("companion"); });
        }
        LinearLayout note = card(c, "A note from your mentor", motivation());
        addButton(note, "Refresh reminder  ↻", false, () -> showDashboard("companion"));
        LinearLayout reset = card(c, "When progress hits a setback", "Name the blocker, choose one 10–20 minute step, or move a task to a better day. If you need more support, ask someone you trust.");
    }

    private void renderRewards(LinearLayout c) {
        addHeading(c, "Milestones & rewards", "Your star brightens as you record real learning actions.");
        int count = doneCount();
        String[] names = {"Explorer", "Builder", "Advanced", "Master"};
        String[] rewards = {"Goal starter workbook", "Skill practice pack", "Portfolio checklist", "Mentor session planner"};
        int[] thresholds = {0, 5, 12, 25};
        int level = count >= 25 ? 3 : count >= 12 ? 2 : count >= 5 ? 1 : 0;
        LinearLayout top = card(c, "★  " + names[level], count + " learning actions recorded. Next reward: " + rewards[Math.min(3, level + 1)]);
        addText(top, "Stars earned", 10, MUTED, 7, 0, 0, 0);
        for (int i = 0; i < names.length; i++) {
            LinearLayout item = card(c, (i <= level ? "★  " : "☆  ") + names[i], rewards[i] + "  ·  " + (i <= level ? "Unlocked" : Math.max(0, thresholds[i] - count) + " actions to go"));
        }
    }

    private void renderPlanner(LinearLayout c) {
        addHeading(c, "Make the costs visible", "A savings estimate to help plan resources; it is not financial advice.");
        String costText = prefs.getString("goalCost", "0");
        String savedText = prefs.getString("savings", "0");
        EditText cost = input(c, "Total amount for your goal (₹)", "e.g. 250000", "goalCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText saved = input(c, "Already saved (₹)", "0", "savings", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        int years = Math.max(1, parseInt(prefs.getString("targetYears", "4"), 4));
        LinearLayout result = card(c, "Savings pace", "Based on the remaining goal amount across " + years + " years.");
        long remaining = Math.max(0L, parseLong(costText, 0) - parseLong(savedText, 0));
        addText(result, "Estimated remaining: " + rupees(remaining), 14, INK, 4, 0, 0, 0, true);
        addText(result, "About " + rupees(remaining / (years * 12L)) + " per month · " + rupees(remaining / (years * 365L)) + " per day", 12, MUTED, 7, 0, 0, 0);
        addButton(result, "Recalculate", true, () -> showDashboard("planner"));
        LinearLayout scholarships = card(c, "Scholarships and support", "Check current eligibility and deadlines with the official source or your institution.");
        addButton(scholarships, "National Scholarship Portal  ↗", false, () -> openUrl("https://scholarships.gov.in/"));
        addButton(scholarships, "Search Tamil Nadu student schemes  ↗", false, () -> openSearch("Tamil Nadu official student scholarship schemes"));
        addButton(scholarships, "Ask my college about fee support  ↗", false, () -> openSearch("college student fee concession scholarship India official"));
    }

    private void renderOpportunities(LinearLayout c) {
        addHeading(c, "Opportunities for your next step", "Search current listings related to your course and goal; check dates and eligibility.");
        String field = prefs.getString("course", "your field");
        String[] titles = {"Internships", "Hackathons", "Freelance practice", "Student startup programs"};
        String[] queries = {field + " student internship India", "student hackathon " + field + " India", "beginner freelance projects " + field + " India", "student innovation startup programs India"};
        String[] descriptions = {"Build experience with a supervised role or project.", "Learn by making something with a team.", "Start with a small, clearly scoped portfolio project.", "Explore mentor-supported student innovation programs."};
        for (int i = 0; i < titles.length; i++) {
            final String query = queries[i];
            LinearLayout card = card(c, titles[i], descriptions[i]);
            addButton(card, "Search current options  ↗", false, () -> openSearch(query));
        }
        LinearLayout resume = card(c, "Build your resume step by step", "Choose an opportunity with requirements you can meet, save a project result, then ask a teacher or mentor to review your resume.");
    }

    private void renderPrediction(LinearLayout c) {
        addHeading(c, "How close is your plan to the goal?", "This is a plan-alignment estimate—not a probability or promise of success.");
        int clarity = prefs.getString("goal", "").length() > 35 ? 88 : 68;
        int time = Math.min(95, 25 + parseInt(prefs.getString("weeklyHours", "8"), 8) * 8);
        int actions = Math.min(100, 25 + doneCount() * 8);
        int score = Math.min(94, Math.round(clarity * .25f + time * .25f + actions * .3f + Math.min(100, 25 + doneCount() * 7) * .2f));
        LinearLayout hero = card(c, score + "% plan alignment", "The estimate uses your goal clarity, weekly available hours, and actions logged in the app.");
        addButton(hero, "Log today’s progress  →", true, () -> showDashboard("coach"));
        LinearLayout factors = card(c, "What influences this estimate?", "These factors explain how the preview calculates its indicator.");
        addText(factors, "Goal clarity: " + clarity + "%", 12, INK, 8, 0, 0, 0);
        addText(factors, "Weekly time fit: " + time + "%", 12, INK, 6, 0, 0, 0);
        addText(factors, "Actions logged: " + actions + "%", 12, INK, 6, 0, 0, 0);
        addHint(factors, "Use the number as a planning prompt, not as a measure of your worth. Real outcomes depend on many things this demo cannot model.");
    }

    private void renderTwin(LinearLayout c) {
        addHeading(c, "Your learning digital twin", "Compare different time assumptions; these scenarios are illustrative, not validated predictions.");
        LinearLayout model = card(c, "Your profile model", "Goal: " + prefs.getString("goal", "Not set") + "\nRoutine: " + prefs.getString("routine", "Not set") + "\nWeekly focus: " + prefs.getString("weeklyHours", "8") + " hours\nInterest cue: " + firstInterest());
        LinearLayout scenario = card(c, "Try a weekly-time scenario", "Move the slider to see how a different study-time assumption may change the plan.");
        SeekBar slider = new SeekBar(this);
        slider.setMax(30);
        int baseHours = parseInt(prefs.getString("weeklyHours", "8"), 8);
        slider.setProgress(Math.max(0, Math.min(30, prefs.getInt("scenarioHours", baseHours))));
        TextView value = text("Possible weekly hours: " + slider.getProgress(), 12, PURPLE, true);
        scenario.addView(value);
        scenario.addView(slider);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int n, boolean user) { value.setText("Possible weekly hours: " + n); prefs.edit().putInt("scenarioHours", n).apply(); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        int target = Math.max(1, parseInt(prefs.getString("targetYears", "4"), 4));
        LinearLayout estimates = card(c, "Planning scenarios", "Current plan: ~" + target + " years\nRecorded actions: ~" + Math.max(1, target - doneCount() / 10) + " years\nAdjusted time: compare your available hours and revisit the roadmap.");
        LinearLayout explain = card(c, "How the twin works", "Inputs: self-reported routine, weekly hours, goal timeline, and actions you mark complete. Output: scenario comparisons to help you discuss a realistic pace.");
    }

    private void renderProfile(LinearLayout c) {
        addHeading(c, "Make your plan fit your life", "Your answers are editable and saved on this device.");
        LinearLayout about = card(c, "About you", "Used to tailor planning and learning suggestions.");
        input(about, "Name", "Your name", "name", InputType.TYPE_CLASS_TEXT);
        input(about, "Role", "Student / Teacher / Employee", "role", InputType.TYPE_CLASS_TEXT);
        input(about, "Course / profession", "Your course", "course", InputType.TYPE_CLASS_TEXT);
        input(about, "Year / experience", "e.g. 1st year", "studyYear", InputType.TYPE_CLASS_TEXT);
        input(about, "Goal", "Your goal", "goal", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input(about, "Target years", "4", "targetYears", InputType.TYPE_CLASS_NUMBER);
        LinearLayout schedule = card(c, "Routine and interests", "Update these whenever your schedule changes.");
        input(schedule, "Classes / work hours", "9 AM–4 PM", "routine", InputType.TYPE_CLASS_TEXT);
        input(schedule, "Daily travel hours", "2", "travelHours", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(schedule, "Weekly focus hours", "8", "weeklyHours", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(schedule, "Hobbies and interests", "Chess, cars, music…", "hobbies", InputType.TYPE_CLASS_TEXT);
        LinearLayout costs = card(c, "Goal costs and savings", "Enter costs in rupees; the resource planner updates from these values.");
        input(costs, "School fees per year (₹)", "0", "schoolFee", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "College fees per year (₹)", "0", "collegeFee", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "Courses / exams (₹)", "0", "courseCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "Tools / laptop (₹)", "0", "toolsCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "Other goal costs (₹)", "0", "otherCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "Total goal amount (₹)", "0", "goalCost", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(costs, "Already saved (₹)", "0", "savings", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        addButton(costs, "Save and return home", true, () -> showDashboard("home"));
        addButton(costs, "Sign out", false, () -> { prefs.edit().putBoolean("signedIn", false).apply(); showLogin(); });
    }

    private void addTaskCheck(LinearLayout parent, String label, String key) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setTextColor(INK);
        cb.setTextSize(12);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));
        cb.setPadding(0, dp(3), 0, dp(3));
        cb.setChecked(prefs.getBoolean(key, false));
        parent.addView(cb, fullHeight(-2));
        cb.setOnCheckedChangeListener((button, checked) -> {
            boolean was = prefs.getBoolean(key, false);
            prefs.edit().putBoolean(key, checked).apply();
            if (checked && !was) {
                int n = prefs.getInt("actions", 0) + 1;
                prefs.edit().putInt("actions", n).apply();
                if (n == 5 || n == 12 || n == 25) toast("Milestone unlocked: " + currentLevel());
            }
        });
    }

    private int doneCount() { return prefs.getInt("actions", 0); }
    private String currentLevel() { int n = doneCount(); return n >= 25 ? "Master" : n >= 12 ? "Advanced" : n >= 5 ? "Builder" : "Explorer"; }
    private String shortGoal() { String g = prefs.getString("goal", "your goal"); return g.length() > 36 ? g.substring(0, 33) + "…" : g; }

    private String motivation() {
        String mood = prefs.getString("mood", "");
        String interest = firstInterest();
        if (mood.equals("Stressed")) return "When " + interest + " feels difficult, pause and choose one move. For your goal, pick just one manageable step today. It is also okay to reschedule or rest.";
        if (mood.equals("Low on motivation")) return "You do not have to feel confident to take a small step. In " + interest + ", progress comes one decision at a time; your next step can be small, too.";
        if (mood.equals("Tired")) return "Rest is part of a sustainable plan. Choose a lighter task or move it to a day when you have more energy.";
        return "Like practicing " + interest + ", progress comes from useful feedback and trying again. Pick one doable action today; you do not need to solve the whole goal at once.";
    }

    private String firstInterest() {
        String hobbies = prefs.getString("hobbies", "").trim();
        if (!hobbies.isEmpty()) return hobbies.split(",")[0].trim();
        if (prefs.getBoolean("interest_chess", false)) return "chess";
        if (prefs.getBoolean("interest_cars", false)) return "cars and engineering";
        if (prefs.getBoolean("interest_sports", false)) return "sports";
        if (prefs.getBoolean("interest_music", false)) return "music";
        return "your interests";
    }

    private String localExplanation(String question) {
        String topic = prefs.getString("learningTopic", "the topic");
        return "Let’s break " + topic + " into one simple rule, then connect each new detail to it. Since you enjoy " + firstInterest() + ", imagine learning it through a small practice: understand one move, try it once, then adjust after seeing what happened. What specific word or step should we unpack next?";
    }

    private String makeSummary(String raw) {
        String text = raw.trim().replaceAll("\\s+", " ");
        if (text.length() < 20) return "";
        String[] sentences = text.split("(?<=[.!?])\\s+");
        StringBuilder out = new StringBuilder();
        int count = Math.min(sentences.length, Math.max(2, (int)Math.ceil(sentences.length * .45)));
        for (int i = 0; i < count; i++) { if (out.length() > 0) out.append(' '); out.append(sentences[i]); }
        return out.toString();
    }

    private void addModuleTile(LinearLayout parent, String title, String description, String destination) {
        LinearLayout tile = card(parent, title, description);
        addButton(tile, "Open  →", false, () -> showDashboard(destination));
    }

    private void addHeading(LinearLayout parent, String title, String subtitle) {
        addText(parent, title, 22, INK, 3, 3, 0, 5, true);
        addText(parent, subtitle, 12, MUTED, 0, 0, 0, 13);
    }

    private void addHint(LinearLayout parent, String copy) {
        TextView hint = text(copy, 10, 0xFF69658F, false);
        hint.setPadding(dp(11), dp(10), dp(11), dp(10));
        hint.setBackground(round(0xFFF4F2FF, 12));
        LinearLayout.LayoutParams lp = fullHeight(-2); lp.topMargin = dp(9); parent.addView(hint, lp);
    }

    private LinearLayout card(LinearLayout parent, String title, String subtitle) {
        LinearLayout box = column();
        box.setPadding(dp(15), dp(14), dp(15), dp(14));
        box.setBackground(round(Color.WHITE, 19, LINE));
        box.setElevation(0);
        LinearLayout.LayoutParams lp = fullHeight(-2);
        lp.setMargins(0, dp(6), 0, dp(7)); parent.addView(box, lp);
        if (title != null && !title.isEmpty()) addText(box, title, 14, INK, 0, 0, 0, subtitle == null ? 0 : 4, true);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = text(subtitle, 10, MUTED, false);
            sub.setLineSpacing(dp(2), 1f);
            box.addView(sub);
        }
        return box;
    }

    private EditText input(LinearLayout parent, String label, String hint, String key, int type) {
        LinearLayout group = column();
        LinearLayout.LayoutParams glp = fullHeight(-2); glp.topMargin = dp(10); parent.addView(group, glp);
        addText(group, label, 10, MUTED, 0, 0, 0, 5, true);
        EditText edit = new EditText(this);
        edit.setSingleLine((type & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        edit.setTextSize(13);
        edit.setTextColor(INK);
        edit.setHintTextColor(0xFFADB1BF);
        edit.setHint(hint);
        edit.setPadding(dp(11), dp(8), dp(11), dp(8));
        edit.setBackground(round(0xFFFCFCFE, 10, LINE));
        edit.setInputType(type);
        if (key != null && !key.isEmpty()) edit.setText(prefs.getString(key, ""));
        group.addView(edit, fullHeight(-2));
        if (key != null && !key.isEmpty()) edit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { prefs.edit().putString(key, s.toString()).apply(); }
            @Override public void afterTextChanged(Editable e) { }
        });
        return edit;
    }

    private void check(LinearLayout parent, String label, String key) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setTextSize(12);
        cb.setTextColor(INK);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));
        cb.setChecked(prefs.getBoolean(key, false));
        parent.addView(cb, fullHeight(44));
        cb.setOnCheckedChangeListener((button, checked) -> prefs.edit().putBoolean(key, checked).apply());
    }

    private void addButton(LinearLayout parent, String label, boolean primary, Runnable action) {
        Button b = button(label, primary);
        LinearLayout.LayoutParams lp = fullHeight(46); lp.topMargin = dp(8); parent.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(11);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(primary ? Color.WHITE : PURPLE);
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setBackground(round(primary ? PURPLE : Color.WHITE, 15, primary ? PURPLE : LINE));
        return b;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    private void addText(LinearLayout parent, String s, int size, int color, int top, int left, int right, int bottom) {
        addText(parent, s, size, color, top, left, right, bottom, false);
    }

    private void addText(LinearLayout parent, String s, int size, int color, int top, int left, int right, int bottom, boolean bold) {
        TextView t = text(s, size, color, bold);
        LinearLayout.LayoutParams lp = fullHeight(-2);
        lp.setMargins(dp(left), dp(top), dp(right), dp(bottom)); parent.addView(t, lp);
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); return l; }
    private LinearLayout.LayoutParams fullHeight(int h) { return new LinearLayout.LayoutParams(-1, h); }
    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    private GradientDrawable round(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private GradientDrawable round(int color, int radius, int stroke) { GradientDrawable d = round(color, radius); d.setStroke(dp(1), stroke); return d; }
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }
    private String initials(String name) { String[] bits = name.trim().split("\\s+"); return bits.length == 0 ? "M" : bits[0].substring(0, 1).toUpperCase(Locale.ROOT); }
    private int parseInt(String x, int fallback) { try { return (int)Double.parseDouble(x); } catch (Exception e) { return fallback; } }
    private long parseLong(String x, long fallback) { try { return (long)Double.parseDouble(x); } catch (Exception e) { return fallback; } }
    private String rupees(long n) { return "₹" + NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(n); }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
    private void openUrl(String url) { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { toast("No app available to open this link."); } }
    private void openSearch(String query) { openUrl("https://www.google.com/search?q=" + Uri.encode(query)); }
}
