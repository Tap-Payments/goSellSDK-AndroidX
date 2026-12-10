package company.tap.gosellapi.internal.data_managers;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.ArrayList;

import company.tap.gosellapi.internal.api.callbacks.GoSellError;
import company.tap.gosellapi.internal.api.models.Authorize;
import company.tap.gosellapi.internal.api.models.Charge;
import company.tap.gosellapi.internal.api.models.SaveCard;
import company.tap.gosellapi.internal.api.models.Token;
import company.tap.gosellapi.internal.interfaces.IPaymentProcessListener;

/**
 * Dispatches payment callbacks without relying on private Java nestmate accessors.
 * Keeping this as a top-level class avoids verifier-sensitive synthetic bridges
 * when an application runs R8 over the SDK.
 */
final class PaymentProcessListenerDispatcher implements IPaymentProcessListener {
    private static final String TAG = "PaymentDataManager";

    @NonNull
    private final ArrayList<IPaymentProcessListener> listeners = new ArrayList<>();

    void addListener(@NonNull IPaymentProcessListener listener) {
        listeners.add(listener);
    }

    void removeListener(@NonNull IPaymentProcessListener listener) {
        listeners.remove(listener);
    }

    @NonNull
    ArrayList<IPaymentProcessListener> getListeners() {
        return listeners;
    }

    @Override
    public void didReceiveCharge(Charge charge) {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.didReceiveCharge(charge);
            } catch (Exception exception) {
                logCallbackFailure("didReceiveCharge", exception);
            }
        }
    }

    @Override
    public void didReceiveAuthorize(Authorize authorize) {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.didReceiveAuthorize(authorize);
            } catch (Exception exception) {
                logCallbackFailure("didReceiveAuthorize", exception);
            }
        }
    }

    @Override
    public void didReceiveError(GoSellError error) {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.didReceiveError(error);
            } catch (Exception exception) {
                logCallbackFailure("didReceiveError", exception);
            }
        }
    }

    @Override
    public void didReceiveSaveCard(SaveCard saveCard) {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.didReceiveSaveCard(saveCard);
            } catch (Exception exception) {
                logCallbackFailure("didReceiveSaveCard", exception);
            }
        }
    }

    @Override
    public void didCardSavedBefore() {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.didCardSavedBefore();
            } catch (Exception exception) {
                logCallbackFailure("didCardSavedBefore", exception);
            }
        }
    }

    @Override
    public void fireCardTokenizationProcessCompleted(Token token) {
        for (IPaymentProcessListener listener : listeners) {
            try {
                listener.fireCardTokenizationProcessCompleted(token);
            } catch (Exception exception) {
                logCallbackFailure("fireCardTokenizationProcessCompleted", exception);
            }
        }
    }

    private static void logCallbackFailure(String callback, Exception exception) {
        Log.e(TAG, callback + " failed while notifying a payment listener", exception);
    }
}
