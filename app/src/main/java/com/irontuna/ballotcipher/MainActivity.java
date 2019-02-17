package com.irontuna.ballotcipher;

import android.app.*;
import android.os.*;
import java.util.*;
import android.content.*;
import android.content.SharedPreferences.Editor;

import android.view.View.*;
import android.view.*;

import android.widget.AdapterView.*;
import android.widget.ArrayAdapter;
import android.widget.*;
import android.view.inputmethod.*;




public class MainActivity extends Activity 
{
	public static final String EXTRA_MESSAGE = "com.mangomonkeysoftware.android.message";
	private ArrayAdapter<String> listAdapter ;
  	private int index;
	private int voteCount;
	
	//SharedPreferences prefs=this.getSharedPreferences("yourPrefsKey",Context.MODE_PRIVATE);
	//Editor edit=prefs.edit();
	
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

		final RelativeLayout rlCanvas = (RelativeLayout) findViewById(R.id.rlCanvas);
		final ListView nameList = (ListView) findViewById(R.id.nameList);
		final EditText nameEdit = (EditText) findViewById(R.id.nameEdit);
		final EditText questionEdit = (EditText) findViewById(R.id.questionEdit);
		final TextView questionText = (TextView) findViewById(R.id.questionText);
		final ArrayList<String> vote = new ArrayList<String>();
		String[] nameS = new String[] {  };  

		questionEdit.setOnKeyListener(new OnKeyListener() {
				@Override
				public boolean onKey(View v, int KeyCode, KeyEvent event)
				{
					if (KeyCode == 66 && event.getAction() == KeyEvent.ACTION_UP)
					{
						questionText.setText("Question: " + questionEdit.getText().toString());
						rlCanvas.removeView(questionEdit);
					}
					return false;
				}
			});

		nameEdit.setOnKeyListener(new OnKeyListener() {
				@Override
				public boolean onKey(View v, int KeyCode, KeyEvent event)
				{
					if (KeyCode == 66 && event.getAction() == KeyEvent.ACTION_UP)
					{
						String name = nameEdit.getText().toString();
						listAdapter.add(name);
						nameEdit.setText("");
					}
					return false;
				}
			});
			
		//final Set<String> set = prefs.getStringSet("yourPrefsKey", null);
		final ArrayList<String> nameListArray=new ArrayList<String>(); //(set);
		nameListArray.addAll(Arrays.asList(nameS));
		listAdapter = new ArrayAdapter<String>(this, R.layout.simplerow, nameListArray);
		nameList.setAdapter(listAdapter);
		nameList.setOnItemClickListener(new OnItemClickListener() {

				@Override
				public void onItemClick(AdapterView<?> adapter, View v, final int position, long id)
				{
					InputMethodManager imm = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
					imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
					voteCount++;
					if (vote.size() < (nameListArray.size() - 1))
					{
						final AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
						builder.setTitle("Vote or Delete");
						builder.setCancelable(true);
						builder.setPositiveButton("Vote", new DialogInterface.OnClickListener() {

								public void onClick(DialogInterface dialog, int which)
								{
									Object listItem = nameList.getItemAtPosition(position);
									vote.add(index, listItem.toString());
									index++;	
									dialog.dismiss();
								}
							});

						builder.setNegativeButton("Delete", new DialogInterface.OnClickListener() {

								@Override
								public void onClick(DialogInterface dialog, int which)
								{
									listAdapter.remove(listAdapter.getItem(position));
									dialog.dismiss();
								}
							});
						AlertDialog alert = builder.create();

						alert.show();
					}
					if(vote.size() == (nameListArray.size() - 2)) {
						final AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
						builder.setTitle("Vote or Delete");
						builder.setCancelable(true);
						builder.setPositiveButton("Vote", new DialogInterface.OnClickListener() {

								public void onClick(DialogInterface dialog, int which)
								{
									Object listItem = nameList.getItemAtPosition(position);
									vote.add(index, listItem.toString());
									index++;	
									dialog.dismiss();
									//edit.putStringSet("yourKey", set);
									//edit.commit();
									
									Intent intent = new Intent(MainActivity.this, ResultActivity.class);
									ArrayList<String> message = vote;
									intent.putExtra(EXTRA_MESSAGE, message);
									startActivity(intent);
								}
							});

						builder.setNegativeButton("Delete", new DialogInterface.OnClickListener() {

								@Override
								public void onClick(DialogInterface dialog, int which)
								{
									listAdapter.remove(listAdapter.getItem(position));
									dialog.dismiss();
								}
							});
						AlertDialog alert = builder.create();

						alert.show();
						
					}
				};
			});
	}
	@Override
	public boolean onCreateOptionsMenu(Menu menu) { 
		MenuInflater inflater = getMenuInflater(); 
		inflater.inflate(R.menu.main_menu, menu); 
		return true; 
	}

	public boolean onOptionsItemSelected(MenuItem item) { 
		switch (item.getItemId()) { 
			case R.id.help: 
				Toast.makeText(this, "hey", Toast.LENGTH_LONG).show(); 
				return true; 
			default: 
				return super.onOptionsItemSelected(item); 
		} 
	} 
}
