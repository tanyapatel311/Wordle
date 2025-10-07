package util;

import java.util.ArrayList;
import java.util.List;

// Base class for models that can be observed by ModelListeners
public abstract class ObservableModel {
    private final List<ModelListener> listeners = new ArrayList<>();
    public void addListener(ModelListener l) { listeners.add(l); }
    public void removeListener(ModelListener l) { listeners.remove(l); }
    protected void notifyListeners() { for (ModelListener l : listeners) l.onModelChanged(); }
}
