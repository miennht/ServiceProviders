package fantasticmassage.com;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.concurrent.ExecutionException;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link ValidateTokenFragment.OnFragmentInteractionListener} interface
 * to handle interaction events.
 * Use the {@link ValidateTokenFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ValidateTokenFragment extends Fragment implements ValidateTokenAsyncResponseInterface{
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private static Context mContext;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public ValidateTokenFragment() {
        // Required empty public constructor
    }
    public static ValidateTokenFragment newInstance(Context context, String param2) {
        ValidateTokenFragment fragment = new ValidateTokenFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

        //User profile from the url
        //Uri data = this.getIntent().getData();
//        String data = mParam2;
//        System.out.println("Deep link clicked, data: " + data);
//        if (data != null /*&& data.isHierarchical()*/) {
//            //String strUri = this.getIntent().getDataString();
//            //System.out.println("Deep link clicked, uri: " + uri);
//            Uri uri = Uri.parse(data);
//            String server = uri.getAuthority();
//            String path = uri.getPath();
//            String protocol = uri.getScheme();
//            Set<String> args = uri.getQueryParameterNames();
//            String token = uri.getQueryParameter("token");
//            System.out.println("Deep link clicked, token: " + token);
//            String emailAddress = token.substring(0,token.indexOf(":"));
//            System.out.println("Deep link clicked, emailAddress: " + emailAddress);
//            Boolean isTokenValid = validateToken(emailAddress, token);
//            System.out.println("Deep link clicked, isTokenValid: " + isTokenValid);
//            if (!isTokenValid){
//                Toast.makeText(mContext,"Invalid token",Toast.LENGTH_LONG).show();
//                getActivity().finish();
//            }
//        }
//
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_validate_token, container, false);
    }

    // TODO: Rename method, update argument and hook method into UI event
    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
            mListener.onFragmentInteraction(uri);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            mListener = (OnFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     * <p>
     * See the Android Training lesson <a href=
     * "http://developer.android.com/training/basics/fragments/communicating.html"
     * >Communicating with Other Fragments</a> for more information.
     */
    public interface OnFragmentInteractionListener {
        // TODO: Update argument type and name
        void onFragmentInteraction(Uri uri);
    }
    private Boolean validateToken(String emailAddress, String token){
        ValidateTokenAsync validateTokenAsync = new ValidateTokenAsync(mContext);
        validateTokenAsync.delegate = this;
        boolean isTokenValid = false;
        try {
            isTokenValid = validateTokenAsync.execute(emailAddress, token).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return isTokenValid;
    }

    @Override
    public void processValidateTokenFinish(Boolean result) {
        if(result){

            //displayNewPasswordScreen();
        }
        else
            Toast.makeText(ValidateTokenFragment.mContext, "MSG_TOKEN_NOTVALID", Toast.LENGTH_SHORT).show();
    }
}
