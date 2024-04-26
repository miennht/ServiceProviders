package fantasticmassage.com;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link RegisterCustomer_BankAccountFragment_AccountLinkFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class RegisterCustomer_BankAccountFragment_AccountLinkFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static Context mContext;
    private static String  mAccountLink;

    public RegisterCustomer_BankAccountFragment_AccountLinkFragment() {
        // Required empty public constructor
    }

    public static RegisterCustomer_BankAccountFragment_AccountLinkFragment newInstance(Context context, String accountLink) {
        RegisterCustomer_BankAccountFragment_AccountLinkFragment fragment = new RegisterCustomer_BankAccountFragment_AccountLinkFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, accountLink);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mAccountLink = getArguments().getString(ARG_PARAM1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_register_customer_account_link, container, false);
        TextView textView =(TextView) rootView.findViewById(R.id.register_bank_account_account_link_txtAccountLink);
        textView.setClickable(true);
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        String text = "<a href='" + mAccountLink + "'> ClICK HERE </a>";
        textView.setText(Html.fromHtml(text));
        ImageButton btnBack = (ImageButton) rootView.findViewById(R.id.register_bank_account_account_link_btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
                //getActivity().getFragmentManager().popBackStack();
            }
        });
        return rootView;
    }
}