package velopoint.thread;

import velopoint.dao.BicycleDAO;
import javax.swing.SwingUtilities;
import java.util.List;
import java.util.function.Consumer;

// Runnable запускается в отдельном Thread, а результат передаётся в EDT Swing.
public class BicycleLoader implements Runnable {
    private final BicycleDAO dao;
    private final Consumer<List<Object[]>> onLoaded;
    private final Consumer<Exception> onError;

    public BicycleLoader(BicycleDAO dao, Consumer<List<Object[]>> onLoaded,
                         Consumer<Exception> onError) {
        this.dao = dao;
        this.onLoaded = onLoaded;
        this.onError = onError;
    }

    @Override public void run() {
        try {
            List<Object[]> rows = dao.getAll();
            SwingUtilities.invokeLater(() -> onLoaded.accept(rows));
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> onError.accept(e));
        }
    }
}
