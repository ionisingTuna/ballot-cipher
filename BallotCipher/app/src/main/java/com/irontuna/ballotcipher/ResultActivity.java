package com.irontuna.ballotcipher;

import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.util.*;
import android.view.*;
import android.view.View.*;

public class ResultActivity extends Activity
{
	@Override
	public void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.results);	

		Intent intent = getIntent();
		ArrayList<String> vote = intent.getStringArrayListExtra(MainActivity.EXTRA_MESSAGE);
		ArrayAdapter<String> listAdapter;
		final ListView mainList = (ListView) findViewById( R.id.resultListView );	

		listAdapter = new ArrayAdapter<String>(this, R.layout.simplerow, vote);
		mainList.setAdapter( listAdapter );
	}
}
