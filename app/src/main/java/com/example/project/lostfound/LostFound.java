package com.example.project.lostfound;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project.BaseActivity;
import com.example.project.R;

import java.util.ArrayList;
import java.util.List;

public class LostFound extends BaseActivity {

    private RecyclerView recyclerView;
    private ItemAdapter adapter;
    private List<Item> itemList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lost_found);
        recyclerView = findViewById(R.id.recyclerView);
        Button btnAddItem = findViewById(R.id.btnAddItem);

        dbHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemList = new ArrayList<>();
        adapter = new ItemAdapter(itemList, new ItemAdapter.OnCallClickListener() {
            @Override
            public void onCallClick(Item item) {
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + item.getPhoneNumber()));
                startActivity(callIntent);
            }
        }, new ItemAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Item item) {

                Intent intent = new Intent(LostFound.this, EditItemActivity.class);
                intent.putExtra("ITEM_ID", item.getId());
                intent.putExtra("ITEM_NAME", item.getName());
                intent.putExtra("ITEM_DESCRIPTION", item.getDescription());
                intent.putExtra("ITEM_PHONE", item.getPhoneNumber());
                startActivityForResult(intent, 2);
            }
        });
        recyclerView.setAdapter(adapter);
        loadItems();

        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LostFound.this, AddItemActivity.class);
                startActivityForResult(intent, 1);
            }
        });
    }

    private void loadItems() {
        itemList.clear();
        itemList.addAll(dbHelper.getAllItems());
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if ((requestCode == 1 || requestCode == 2) && resultCode == RESULT_OK) {
            loadItems();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
