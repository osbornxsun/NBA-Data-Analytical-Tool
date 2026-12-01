package e2e;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Small helpers for driving a Swing panel from a test like a user would.
 * Every read and write happens on the Event Dispatch Thread, as Swing requires.
 */
final class SwingDriver {

  private static final Duration TIMEOUT = Duration.ofSeconds(5);

  private final Container root;

  SwingDriver(Container root) {
    this.root = root;
  }

  /** Finds a component by the name the view gave it. */
  <T extends Component> T find(String name, Class<T> type) {
    Component found = search(root, name);
    if (found == null) {
      throw new AssertionError("No component named '" + name + "'");
    }
    return type.cast(found);
  }

  private static Component search(Container container, String name) {
    for (Component child : container.getComponents()) {
      if (name.equals(child.getName())) {
        return child;
      }
      if (child instanceof Container) {
        Component inner = search((Container) child, name);
        if (inner != null) {
          return inner;
        }
      }
    }
    return null;
  }

  void onEdt(Runnable action) {
    try {
      SwingUtilities.invokeAndWait(action);
    } catch (Exception e) {
      throw new AssertionError("Swing action failed", e);
    }
  }

  <T> T read(Supplier<T> query) {
    AtomicReference<T> result = new AtomicReference<>();
    onEdt(() -> result.set(query.get()));
    return result.get();
  }

  /** Waits for the background prediction and the view update to finish. */
  void waitUntil(String description, BooleanSupplier condition) {
    long deadline = System.nanoTime() + TIMEOUT.toNanos();
    while (System.nanoTime() < deadline) {
      if (read(condition::getAsBoolean)) {
        return;
      }
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new AssertionError("Interrupted while waiting for: " + description);
      }
    }
    throw new AssertionError("Timed out waiting for: " + description);
  }
}
