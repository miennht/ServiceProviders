package fantasticmassage.com;

import android.annotation.SuppressLint;
import android.app.DialogFragment;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

import DAO.FileItem;
import DAO.Order;
import DAO.OrderDetails;
import DAO.Payment;
import DAO.SharedViewModel;
import DAO.TransactionSplit;
import DAO.User;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.ListFragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import utility.Params;
import utility.UISettings;
import utility.Utils;

/**
 * Created by Mien Nguyen 10/19/2022
 **/
public class RegisterCustomer_PaymentSummaryFragment extends Fragment {
    private static RadioGroup  rdgDate;
    private static RadioButton rdoThisMonth;
    private static RadioButton rdoDateRange;
    private static EditText txtDateRangeFrom;
    private static EditText txtDateRangeTo;
    private static CheckBox chkAuthorized;
    private static CheckBox chkSubmitted;
    private static CheckBox chkSettled;
    private static CheckBox chkVoided;
    private static CheckBox chkOther;
    private static ImageButton btnBack;
    private static Button   btnSearch;
    private static TextView txtTotalSale;
    private static TextView txtTotalIncome;
    private static ListView lstPaymentList;
    private static final String ARG_PARAM1 = "param1";
    private static Context mContext;
    private static Bundle mBundle;
    private static User mUser;
    private SharedViewModel viewModel;
    RegisterCustomer_PaymentSummaryFragment_PaymentListAdapter mAdapter;
    public RegisterCustomer_PaymentSummaryFragment() {

    }
    public static RegisterCustomer_PaymentSummaryFragment newInstance(Context context, Bundle bundle) {
        RegisterCustomer_PaymentSummaryFragment fragment = new RegisterCustomer_PaymentSummaryFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putBundle(ARG_PARAM1, bundle);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mBundle = getArguments().getBundle(ARG_PARAM1);
        }
        viewModel = new ViewModelProvider(getActivity()).get(SharedViewModel.class);
        viewModel.getUser().observe(getActivity(), new Observer<User>(){
            @Override
            public void onChanged(@Nullable User updatedObject) {
                if (updatedObject != null) {
                    mUser = updatedObject;
                }
            }
        });
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_register_customer_paymentsummary, container, false);
        //UISettings.setupUI(rootView.findViewById(R.id.fragment_register_customer_paymentsummary),getActivity());
        declareAndInitializeData(rootView);
        return rootView;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
    private void declareAndInitializeData(View rootView){
        rdgDate         = (RadioGroup) rootView.findViewById(R.id.fragment_manage_payments_rdgDate);
        rdoThisMonth    = (RadioButton) rootView.findViewById(R.id.fragment_manage_payments_rdoThisMonth);
        rdoDateRange    = (RadioButton) rootView.findViewById(R.id.fragment_manage_payments_rdoDateRange);
        txtDateRangeFrom= (EditText) rootView.findViewById(R.id.fragment_manage_payments_rdoDateRange_txtFromDt);
        txtDateRangeTo  = (EditText) rootView.findViewById(R.id.fragment_manage_payments_rdoDateRange_txtToDt);
        chkAuthorized   = (CheckBox) rootView.findViewById(R.id.fragment_manage_payments_chkAuthorized);
        chkSubmitted    = (CheckBox) rootView.findViewById(R.id.fragment_manage_payments_chkSubmitted);
        chkSettled      = (CheckBox) rootView.findViewById(R.id.fragment_manage_payments_chkSettled);
        chkVoided       = (CheckBox) rootView.findViewById(R.id.fragment_manage_payments_chkVoided);
        chkOther        = (CheckBox) rootView.findViewById(R.id.fragment_manage_payments_chkOther);
        btnBack         = (ImageButton) rootView.findViewById(R.id.fragment_manage_payments_btnBack);
        btnSearch       = (Button) rootView.findViewById(R.id.fragment_manage_payments_btnSearch);
        txtTotalSale    = (TextView) rootView.findViewById(R.id.fragment_manage_payments_incoming_txtSaleTotal);
        txtTotalIncome  = (TextView) rootView.findViewById(R.id.fragment_manage_payments_incoming_txtIncomeTotal);
        lstPaymentList  = (ListView)rootView.findViewById(R.id.fragment_manage_payments_lstPaymentList);
        lstPaymentList.setVisibility(View.VISIBLE);

        txtDateRangeFrom.setOnClickListener(new View.OnClickListener(){
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v){
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        txtDateRangeFrom.setText(String.valueOf(month + 1) + "/" + day + "/" + year);
                    }
                };
                newFragment.show(getActivity().getFragmentManager(), "DatePicker");
            }
        });
        txtDateRangeTo.setOnClickListener(new View.OnClickListener(){
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v){
				/*Note: MienNguyen 02/28/2017 Inside the DatePickerFragment, the method onDateSet will be called back
				 * to this DatePickerActivity.onDateSet() to update the UI. It is specified for one field, not generic, can't discriminate
				 * which field the DatePickerDialog is shown for. Therefore, I selected the way to override the onDateSet method in the main activity like below
				// Create a new DatePickerFragment
				DialogFragment newFragment = new DatePickerFragment();
				System.out.println("Inside btnChangeBirthDate onClick, newDialogFragment: " + newFragment);
				// Display DatePickerFragment
				newFragment.show(getFragmentManager(), "DatePicker");
				*/
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        txtDateRangeTo.setText(String.valueOf(month + 1) + "/" + day + "/" + year);
                    }
                };
                newFragment.show(getActivity().getFragmentManager(), "DatePicker");
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
            }
        });
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchPayments();
                
                mAdapter.notifyDataSetChanged();
            }
        });

    }
    private void searchPayments(){
        ArrayList<Payment> paymentList  = new ArrayList<Payment>();
        ArrayList<TransactionSplit> transactionSplitList  = new ArrayList<TransactionSplit>();
        BigDecimal totalSaleAmt     = new BigDecimal(0.0, MathContext.DECIMAL64);
        BigDecimal totalIncomeAmt   = new BigDecimal(0.0, MathContext.DECIMAL64);
        JSONArray fromToRange       = getSelectedDateRange();
        JSONArray paymentStatus     = getPaymentStatus();
        //The system will search for the payments whose isRefunded NOT NULL. The payment whose isRefunded = null is the payment created to refund the original payment.
        //We want to search for original payments, we don't want to include the refundING payments
        //Mien Note 10/28/2022: As of now, the system use PYMT.SYS_LAST_UPD_DT to compare against fromToRange. It needs the field of "BrainTree Payment Creation"
        //Mien Note 11/02/2022: Fixed, Added brainTreeTransactionCreatedDt field
        LoadPaymentsAsync_ByUserId loadPaymentsAsync_byUserId = new LoadPaymentsAsync_ByUserId(mContext, mUser.getUserId());
        LoadTransactionSplitsAsync_ArtistPayout loadTransactionSplitsAsync_artistPayout = new LoadTransactionSplitsAsync_ArtistPayout(mContext, mUser.getUserId());
        try {
            paymentList = loadPaymentsAsync_byUserId.execute(fromToRange.toString(), paymentStatus.toString()).get();
            transactionSplitList = loadTransactionSplitsAsync_artistPayout.execute(fromToRange.toString(), paymentStatus.toString()).get();
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }

        for (Payment payment: paymentList){
            BigDecimal brainTreePaymentAmt = payment.getBrainTreePaymentAmount();
            totalSaleAmt = totalSaleAmt.add(brainTreePaymentAmt);
        }
        for (TransactionSplit transactionSplit:transactionSplitList){
            //MIEN Note 11/06/2022: The transactionSplitAmt for Artist Income is stored negatively in the DB to express that 'FMS pays Artist'
            BigDecimal tranSplitAmt = transactionSplit.getTransactionSplitAmt().negate(MathContext.DECIMAL64);
            totalIncomeAmt = totalIncomeAmt.add(tranSplitAmt);
        }
        txtTotalSale.setText(String.valueOf(totalSaleAmt));
        txtTotalIncome.setText(String.valueOf(totalIncomeAmt));
        mAdapter = new RegisterCustomer_PaymentSummaryFragment_PaymentListAdapter(mContext, paymentList);
        lstPaymentList.setAdapter(mAdapter);
    }

    private JSONArray getSelectedDateRange(){
        JSONArray fromToRange = new JSONArray();
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        c.set(Calendar.DAY_OF_MONTH, 1);
        Date firstDayOfMonth = c.getTime();
        String strFirstDayOfMonth = firstDayOfMonth.toString().substring(8, 10);
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        Date lastDayOfMonth = c.getTime();
        String strLastDayOfMonth = lastDayOfMonth.toString().substring(8, 10);
        switch (rdgDate.getCheckedRadioButtonId()) {
            case R.id.fragment_manage_payments_rdoThisMonth: {
                try {
                    fromToRange.put(0, String.valueOf(month + 1) + '-' + strFirstDayOfMonth + '-' + year);
                    fromToRange.put(1, String.valueOf(month + 1) + '-' + strLastDayOfMonth + '-' + year);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return fromToRange;
            }
            case R.id.fragment_manage_payments_rdoDateRange: {
                try {
                    String dateFrom = txtDateRangeFrom.getText().toString().trim().replace("/","-");
                    String dateTo   = txtDateRangeTo.getText().toString().trim().replace("/","-");
                    fromToRange.put(0, (dateFrom!=null)?dateFrom : null);
                    fromToRange.put(1, (dateTo!=null)?dateTo : null);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return fromToRange;
            }
            default: {
                return fromToRange;
            }

        }
    }
    private JSONArray getPaymentStatus(){
        JSONArray statusList = new JSONArray();
        if(chkAuthorized.isChecked()){
            statusList.put(Params.PAYMENT_STATUS_AUTHORIZED);
        }
        if(chkSubmitted.isChecked()){
            statusList.put(Params.PAYMENT_STATUS_SUBMITTED);
        }
        if(chkSettled.isChecked()){
            statusList.put(Params.PAYMENT_STATUS_SETTLED);
        }
        if(chkVoided.isChecked()){
            statusList.put(Params.PAYMENT_STATUS_VOIDED);
        }
        if(chkOther.isChecked()){
            statusList.put(Params.PAYMENT_STATUS_AUTHORIZING);
            statusList.put(Params.PAYMENT_STATUS_AUTHORIZATION_EXPIRED);
            statusList.put(Params.PAYMENT_STATUS_SETTLEMENT_PENDING);
            statusList.put(Params.PAYMENT_STATUS_SETTLEMENT_DECLINED);
            statusList.put(Params.PAYMENT_STATUS_FAILED);
            statusList.put(Params.PAYMENT_STATUS_GATEWAY_REJECTED);
            statusList.put(Params.PAYMENT_STATUS_PROCESSOR_DECLINED);
            statusList.put(Params.PAYMENT_STATUS_SETTLING);
        }
        return statusList;
    }

}
