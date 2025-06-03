package com.elitesoft.salessystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.elitesoft.salessystem.R;
import com.elitesoft.salessystem.common.BaseActivity;
import com.elitesoft.salessystem.common.SharedPreferenceManager;
import com.elitesoft.salessystem.interfaces.DrawerItemClickListner;
import com.elitesoft.salessystem.model.DrawerItemModel;
import com.elitesoft.salessystem.model.MenuListNavigation;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class DrawarAdapter extends BaseAdapter {

    private LayoutInflater lInflater;
    private ArrayList<MenuListNavigation> listStorage;
    DrawerItemClickListner drawerItemClickListner;
    private SharedPreferenceManager mPreferenceManager;


    //public ViewHolder listViewHolder;
    Context context;

    public DrawarAdapter(Context context, ArrayList<MenuListNavigation> customizedListView, DrawerItemClickListner drawerItemClickListner) {
        lInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        listStorage = customizedListView;
        this.context = context;
        this.drawerItemClickListner = drawerItemClickListner;
        mPreferenceManager = new SharedPreferenceManager(this.context);
    }


    @Override
    public int getCount() {
        return listStorage.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final ViewHolder listViewHolder;
        if (convertView == null) {
            listViewHolder = new ViewHolder();
            convertView = lInflater.inflate(R.layout.row_sidemenu, parent, false);

            listViewHolder.llListItem = (LinearLayout) convertView.findViewById(R.id.llListItem);
            listViewHolder.tvName = (TextView) convertView.findViewById(R.id.tvName);
            listViewHolder.ivIcon = (ImageView) convertView.findViewById(R.id.ivIcon);

            convertView.setTag(listViewHolder);

        } else {
            listViewHolder = (ViewHolder) convertView.getTag();
        }

        //  listViewHolder.ivIcon.setImageResource(listStorage.get(position).getIcon());
        String name = listStorage.get(position).getName();

        if (name.equals("Dashboards")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_home);
        } else if (name.equals("Order Dashboard")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.survey_evalution);
        } else if (name.equals("Sales Dashboard")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.stock_request);
        } else if (name.equals("Stock Request")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.stock_request);
        } else if (name.equals("Van Inventory")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.manage_inventory);
        } else if (name.equals("Customer")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.customer);
        }else if (name.equals("EDS Customer")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.customer);
        }else if (name.equals("Update Customer")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.customer);
        } else if (name.equals("Unload Stock")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.stock_request);
        } else if (name.equals("Depo Supply")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.depo_supply);
        } else if (name.equals("Expense")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.expense);
        } else if (name.equals("Competitor Campaign")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.competitoon);
        } else if (name.equals("Survey Evaluation")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.survey_evalution);
        } else if (name.equals("Cash Deposit")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_icon_collection_ring);
        } else if (name.equals("Report")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.report);
        } else if (name.equals("Delivery List")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.report);
        } else if (name.equals("Journey Plan")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_journey);
        } else if (name.equals("Competitor Information")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_compe);
        } else if (name.equals("Sensory Survey")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_survey);
        } else if (name.equals("Data Posting")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_icon_print);
        } else if (name.equals("Product Catalog")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_product);
        } else if (name.equals("Payment & Collection")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_icon_collection_ring);
        } else if (name.equals("Promotion Accountability")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_product);
        } else if (name.equals("tasklist")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_survey);
        } else if (name.equals("Route Coverage")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.track);
        } else if (name.equals("Customer Dashboard")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.customer);
        } else if (name.equals("Performance Analysis")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.salesreport);
        } else if (name.equals("Material Analysis")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.inspection);
        } else if (name.equals("Route Order")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.survey_evalution);
        } else if (name.equals("Route Invoices")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.salesreport);
        } else if (name.equals("Route Collection")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_colliction_report);
        } else if (name.equals("Route Expenses")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.expense);
        } else if (name.equals("Customer List")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.customer);
        } else if (name.equals("Salesman List")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_salesmen);
        } else if (name.equals("Vehicle List")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_vehicle);
        } else if (name.equals("Pricing Plan")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_price);
        } else if (name.equals("Discount")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_discount);
        } else if (name.equals("Master Data")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_master_data);
        } else if (name.equals("Transaction")) {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_transaction);
        } else {
            listViewHolder.ivIcon.setImageResource(R.drawable.ic_logout);
        }

        listViewHolder.tvName.setText(listStorage.get(position).getName());
        listViewHolder.llListItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerItemClickListner.OnDrawerItemClicked(position, -1);
            }
        });
        return convertView;
    }

    public class ViewHolder {

        LinearLayout llListItem;
        TextView tvName;
        ImageView ivIcon;

    }
}