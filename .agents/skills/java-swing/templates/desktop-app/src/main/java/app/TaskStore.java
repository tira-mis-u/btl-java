package app;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * The app's data: tasks, and the views that pick from them. No Swing here, so tests run it
 * without a display. Changed on the EDT only; listeners run on the EDT.
 */
public final class TaskStore {

    public record Task(long id, String title, String tag, LocalDate due, boolean done) {
        Task withDone(boolean d) {
            return new Task(id, title, tag, due, d);
        }
    }

    /** A place in the sidebar. */
    public enum View {
        INBOX("Inbox", "Tasks you haven't finished", "%d open"),
        TODAY("Today", "Due today or overdue", "%d due today or overdue"),
        UPCOMING("Upcoming", "Due in the next 14 days", "%d due in the next 14 days"),
        DONE("Done", "Finished tasks", "%d finished");

        public final String title;
        public final String subtitle;
        /** The subtitle when there are tasks, with their number. */
        public final String count;

        View(String title, String subtitle, String count) {
            this.title = title;
            this.subtitle = subtitle;
            this.count = count;
        }
    }

    private final List<Task> tasks = new ArrayList<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private final LocalDate today;
    private long nextId = 1;

    public TaskStore(LocalDate today) {
        this.today = today;
    }

    public LocalDate today() {
        return today;
    }

    public void addListener(Runnable r) {
        listeners.add(r);
    }

    private void changed() {
        listeners.forEach(Runnable::run);
    }

    public Task add(String title, String tag, LocalDate due) {
        Task t = new Task(nextId++, title, tag, due, false);
        tasks.add(t);
        changed();
        return t;
    }

    public void setDone(long id, boolean done) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id() == id) {
                tasks.set(i, tasks.get(i).withDone(done));
                changed();
                return;
            }
        }
    }

    private Predicate<Task> filter(View v) {
        return switch (v) {
            case INBOX -> t -> !t.done();
            case TODAY -> t -> !t.done() && t.due() != null && !t.due().isAfter(today);
            case UPCOMING -> t -> !t.done() && t.due() != null && t.due().isAfter(today)
                    && !t.due().isAfter(today.plusDays(14));
            case DONE -> Task::done;
        };
    }

    /** The view's tasks, matching {@code query} (case-insensitive, in title or tag). */
    public List<Task> tasks(View v, String query) {
        String q = query == null ? "" : query.strip().toLowerCase(java.util.Locale.ROOT);
        return tasks.stream().filter(filter(v))
                .filter(t -> q.isEmpty() || t.title().toLowerCase(java.util.Locale.ROOT).contains(q)
                        || (t.tag() != null && t.tag().toLowerCase(java.util.Locale.ROOT).contains(q)))
                .sorted(java.util.Comparator.comparing((Task t) -> t.due() == null ? LocalDate.MAX : t.due())
                        .thenComparing(Task::id))
                .toList();
    }

    public int count(View v) {
        return (int) tasks.stream().filter(filter(v)).count();
    }

    /** A few tasks to show on first run and in screenshots. */
    public static TaskStore sample(LocalDate today) {
        TaskStore s = new TaskStore(today);
        s.add("Review the release notes for 2.4", "Work", today);
        s.add("Reply to Dana about the venue", "Personal", today);
        s.add("Renew the TLS certificate on the staging server", "Ops", today.minusDays(1));
        s.add("Draft the Q3 roadmap", "Work", today.plusDays(3));
        s.add("Book flights for the offsite", "Travel", today.plusDays(6));
        s.add("Read \"Designing Data-Intensive Applications\", chapter 5", "Reading", null);
        s.add("Water the plants", "Home", today.plusDays(1));
        Task t = s.add("Send the invoice for October", "Work", today.minusDays(2));
        s.setDone(t.id(), true);
        return s;
    }
}
