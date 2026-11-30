package interface_adapter.navigation;

import interface_adapter.ViewManagerModel;

/**
 * Switches the active screen. Shared by the home page and by every view's
 * "Back to Home" button. Navigation has no business rules, so it lives in the
 * interface adapter layer and does not need its own Interactor.
 */
public class NavigationController {
    private final ViewManagerModel viewManagerModel;

    public NavigationController(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /** Shows the view registered in the card panel under viewName. */
    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}
