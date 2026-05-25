# Android RecyclerView


# Page 1

Android RecyclerViewTable of Contents1. **Understanding RecyclerView Architecture **2. **RecyclerView vs ListView: Why RecyclerView? **3. **Core Components: Adapter, ViewHolder, and LayoutManager **4. **Building Your First RecyclerView **5. **Advanced Adapter Patterns **6. **DiffUtil for Efficient Updates **7. **Item Decorations and Dividers **8. **Click Handling and User Interactions **9. **Multiple View Types **10. **RecyclerView Animations **11. **Performance Optimization **12. **Summary **Understanding RecyclerView ArchitectureBefore diving into code, let's understand what RecyclerView actually does.
**Question to Consider: ** When you scroll through a list of 1,000 items, does your phone create 1,000 views? What would happen to memory if it did?The Recycling ConceptThink of RecyclerView like a theater with limited seats (views):The theater has 10 visible seats (visible items on screen)Actors (data items) are waiting backstage (in your data list)As one actor leaves the stage from the top, they don't disappearInstead, they quickly change costume (rebind data) and enter from the bottomThis is **view recycling ** - reusing view objects instead of creating new ones.


# Page 2

```Visible Screen Area:┌─────────────────────────────┐│ Item 1 (View A) ────────────┼──┐│ Item 2 (View B)             │  ││ Item 3 (View C)             │  │ Visible: 7 views│ Item 4 (View D)             │  │ Created: 7 views│ Item 5 (View E)             │  ││ Item 6 (View F)             │  ││ Item 7 (View G) ────────────┼──┘└─────────────────────────────┘User scrolls down ↓┌─────────────────────────────┐│ Item 2 (View B) ────────────┼──┐│ Item 3 (View C)             │  ││ Item 4 (View D)             │  │ Visible: 7 views│ Item 5 (View E)             │  │ Created: STILL 7!│ Item 6 (View F)             │  │ View A was recycled│ Item 7 (View G)             │  │ and rebound to Item 8│ Item 8 (View A - Recycled!) ┼──┘└─────────────────────────────┘
```RecyclerView Architecture Diagram
```┌────────────────────────────────────────────────┐│           RecyclerView Container               ││                                                ││  ┌──────────────────────────────────────────┐ ││  │        LayoutManager                     │ ││  │  (Positions items: Linear/Grid/Stagger) │ ││  └──────────────────────────────────────────┘ ││                                                ││  ┌──────────────────────────────────────────┐ ││  │            Adapter                        │ ││  │  • Creates ViewHolders                   │ ││  │  • Binds data to views                   │ ││  │  • Manages data set                      │ │


# Page 3

│  └──────────────────────────────────────────┘ ││                                                ││  ┌──────────────────────────────────────────┐ ││  │         RecyclerView Pool                │ ││  │  [ViewHolder] [ViewHolder] [ViewHolder]  │ ││  │  (Recycled views waiting to be reused)   │ ││  └──────────────────────────────────────────┘ ││                                                ││  ┌──────────────────────────────────────────┐ ││  │        ItemDecoration                    │ ││  │  (Draws dividers, spacing, etc.)         │ ││  └──────────────────────────────────────────┘ │└────────────────────────────────────────────────┘
```
**Think About: ** How is this different from creating a new view for each scroll position?RecyclerView vs ListView: Why RecyclerView?The Old Way: ListView
```java// ListView - creates views unnecessarilypublic class OldListViewAdapter extends BaseAdapter {        @Override    public View getView(int position, View convertView, ViewGroup parent) {        if (convertView == null) {            convertView = inflater.inflate(R.layout.item_layout, parent, false);        }                // No enforced ViewHolder pattern        TextView textView = convertView.findViewById(R.id.textView); // SLOW!        textView.setText(data.get(position));                return convertView;    }


# Page 4

}
```
**Problems with ListView: **1. findViewById() called every time (performance hit)2. ViewHolder pattern not enforced3. Only vertical scrolling4. No built-in animations5. Limited customizationThe Modern Way: RecyclerView
```java// RecyclerView - enforces ViewHolder patternpublic class ModernRecyclerAdapter extends RecyclerView.Adapter<ModernRecyclerAdapter.ViewHolder> {        static class ViewHolder extends RecyclerView.ViewHolder {        TextView textView;                ViewHolder(View itemView) {            super(itemView);            textView = itemView.findViewById(R.id.textView); // Called ONCE        }    }        @Override    public void onBindViewHolder(ViewHolder holder, int position) {        // Just set data - no findViewById!        holder.textView.setText(data.get(position));    }}
```
**Benefits of RecyclerView: **1. ✓ Enforced ViewHolder pattern (better performance)2. ✓ Flexible layouts (Linear, Grid, Staggered)3. ✓ Built-in animations4. ✓ Item decorations5. ✓ Better separation of concerns


# Page 5

**Discussion Point: ** Can you think of scenarios where ListView might still be acceptable? When is the extra complexity of RecyclerView worth it?Core Components: Adapter, ViewHolder, and LayoutManagerThe Three PillarsRecyclerView requires three key components to function:
```┌─────────────────┐│  LayoutManager  │ ← How items are positioned│  (LinearLayout  │   (list, grid, staggered)│   Manager)      │└─────────────────┘┌─────────────────┐│    Adapter      │ ← Connects data to views│  (Your custom   │   (creates and binds)│   adapter)      │└─────────────────┘┌─────────────────┐│   ViewHolder    │ ← Holds view references│  (Inner class   │   (findViewById once)│   in adapter)   │└─────────────────┘
```1. ViewHolderThe ViewHolder caches view references for reuse.
```java


# Page 6

public class MyViewHolder extends RecyclerView.ViewHolder {    // Cache view references    public TextView titleText;    public TextView descriptionText;    public ImageView iconImage;        public MyViewHolder(View itemView) {        super(itemView);                // Find views ONCE when ViewHolder is created        titleText = itemView.findViewById(R.id.titleText);        descriptionText = itemView.findViewById(R.id.descriptionText);        iconImage = itemView.findViewById(R.id.iconImage);                // This happens maybe 10-15 times total (for visible items + buffer)        // Not 1000 times if you have 1000 items!    }        // Optional: Add binding logic to ViewHolder    public void bind(MyDataItem item) {        titleText.setText(item.getTitle());        descriptionText.setText(item.getDescription());        iconImage.setImageResource(item.getIconResId());    }}
```2. AdapterThe Adapter manages the data and tells RecyclerView how to display it.
```javapublic class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {        private List<MyDataItem> dataList;        public MyAdapter(List<MyDataItem> dataList) {        this.dataList = dataList;    }        // Called when RecyclerView needs a new ViewHolder    @Override


# Page 7

    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        View view = LayoutInflater.from(parent.getContext())                .inflate(R.layout.item_my_layout, parent, false);        return new MyViewHolder(view);    }        // Called to display data at specified position    @Override    public void onBindViewHolder(MyViewHolder holder, int position) {        MyDataItem item = dataList.get(position);        holder.bind(item);    }        // Total number of items    @Override    public int getItemCount() {        return dataList.size();    }        // ViewHolder class (usually inner class)    static class MyViewHolder extends RecyclerView.ViewHolder {        TextView titleText;        TextView descriptionText;        ImageView iconImage;                MyViewHolder(View itemView) {            super(itemView);            titleText = itemView.findViewById(R.id.titleText);            descriptionText = itemView.findViewById(R.id.descriptionText);            iconImage = itemView.findViewById(R.id.iconImage);        }                void bind(MyDataItem item) {            titleText.setText(item.getTitle());            descriptionText.setText(item.getDescription());            iconImage.setImageResource(item.getIconResId());        }    }}
```
**Key Adapter Methods: **
`onCreateViewHolder() `: Called when RecyclerView needs a new ViewHolder (rare)


# Page 8

`onBindViewHolder() `: Called to bind data to a ViewHolder (frequent during scrolling)
`getItemCount() `: Returns total number of items3. LayoutManagerDetermines how items are arranged.
```java// Linear vertical listLinearLayoutManager linearLayout = new LinearLayoutManager(context);recyclerView.setLayoutManager(linearLayout);// Linear horizontal listLinearLayoutManager horizontalLayout = new LinearLayoutManager(    context,     LinearLayoutManager.HORIZONTAL,     false);recyclerView.setLayoutManager(horizontalLayout);// Grid with 2 columnsGridLayoutManager gridLayout = new GridLayoutManager(context, 2);recyclerView.setLayoutManager(gridLayout);// Staggered grid (like Pinterest)StaggeredGridLayoutManager staggeredLayout = new StaggeredGridLayoutManager(    2, // span count    StaggeredGridLayoutManager.VERTICAL);recyclerView.setLayoutManager(staggeredLayout);
```
**Question: ** When would you use each type of LayoutManager? Think of apps you use daily - which layout does Instagram use for posts? Pinterest? Twitter?Building Your First RecyclerView


# Page 9

Let's build a complete example: a contacts list.Step 1: Add Dependency
```gradle// app/build.gradledependencies {    implementation 'androidx.recyclerview:recyclerview:1.3.2'}
```Step 2: Create Data Model
```javapublic class Contact {    private String name;    private String phoneNumber;    private int avatarResId;        public Contact(String name, String phoneNumber, int avatarResId) {        this.name = name;        this.phoneNumber = phoneNumber;        this.avatarResId = avatarResId;    }        // Getters    public String getName() { return name; }    public String getPhoneNumber() { return phoneNumber; }    public int getAvatarResId() { return avatarResId; }}
```Step 3: Create Item Layout
```xml<!-- res/layout/item_contact.xml --><?xml version="1.0" encoding="utf-8"?><LinearLayout     xmlns:android="http://schemas.android.com/apk/res/android"    android:layout_width="match_parent"


# Page 10

    android:layout_height="wrap_content"    android:orientation="horizontal"    android:padding="16dp"    android:gravity="center_vertical">        <ImageView        android:id="@+id/avatarImage"        android:layout_width="48dp"        android:layout_height="48dp"        android:src="@drawable/ic_person"        android:contentDescription="Contact avatar" />        <LinearLayout        android:layout_width="0dp"        android:layout_height="wrap_content"        android:layout_weight="1"        android:layout_marginStart="16dp"        android:orientation="vertical">                <TextView            android:id="@+id/nameText"            android:layout_width="wrap_content"            android:layout_height="wrap_content"            android:textSize="16sp"            android:textStyle="bold"            android:text="Contact Name" />                <TextView            android:id="@+id/phoneText"            android:layout_width="wrap_content"            android:layout_height="wrap_content"            android:textSize="14sp"            android:textColor="#666666"            android:text="(555) 123-4567" />    </LinearLayout></LinearLayout>
```Step 4: Create Adapter
```javapublic class ContactsAdapter extends 


# Page 11

RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;    private Context context;        public ContactsAdapter(Context context, List<Contact> contacts) {        this.context = context;        this.contacts = contacts;    }        @Override    public ContactViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        // Inflate the item layout        View view = LayoutInflater.from(context)                .inflate(R.layout.item_contact, parent, false);        return new ContactViewHolder(view);    }        @Override    public void onBindViewHolder(ContactViewHolder holder, int position) {        // Get data for this position        Contact contact = contacts.get(position);                // Bind data to views        holder.bind(contact);    }        @Override    public int getItemCount() {        return contacts.size();    }        // ViewHolder class    static class ContactViewHolder extends RecyclerView.ViewHolder {                ImageView avatarImage;        TextView nameText;        TextView phoneText;                ContactViewHolder(View itemView) {            super(itemView);            


# Page 12

            // Find and cache views            avatarImage = itemView.findViewById(R.id.avatarImage);            nameText = itemView.findViewById(R.id.nameText);            phoneText = itemView.findViewById(R.id.phoneText);        }                void bind(Contact contact) {            nameText.setText(contact.getName());            phoneText.setText(contact.getPhoneNumber());            avatarImage.setImageResource(contact.getAvatarResId());        }    }}
```Step 5: Setup in Activity
```xml<!-- res/layout/activity_main.xml --><?xml version="1.0" encoding="utf-8"?><androidx.recyclerview.widget.RecyclerView    xmlns:android="http://schemas.android.com/apk/res/android"    android:id="@+id/recyclerView"    android:layout_width="match_parent"    android:layout_height="match_parent" />
```
```javapublic class MainActivity extends AppCompatActivity {        private RecyclerView recyclerView;    private ContactsAdapter adapter;    private List<Contact> contacts;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Initialize RecyclerView        recyclerView = findViewById(R.id.recyclerView);        


# Page 13

        // Set LayoutManager        recyclerView.setLayoutManager(new LinearLayoutManager(this));                // Prepare data        contacts = generateContacts();                // Create and set adapter        adapter = new ContactsAdapter(this, contacts);        recyclerView.setAdapter(adapter);    }        private List<Contact> generateContacts() {        List<Contact> contacts = new ArrayList<>();        contacts.add(new Contact("Alice Johnson", "(555) 123-4567", R.drawable.avatar_1));        contacts.add(new Contact("Bob Smith", "(555) 234-5678", R.drawable.avatar_2));        contacts.add(new Contact("Charlie Brown", "(555) 345-6789", R.drawable.avatar_3));        contacts.add(new Contact("Diana Prince", "(555) 456-7890", R.drawable.avatar_4));        contacts.add(new Contact("Ethan Hunt", "(555) 567-8901", R.drawable.avatar_5));        // ... more contacts        return contacts;    }}
```
**Exercise: ** Build this contacts list app. Then modify it to:1. Display 20+ contacts2. Change to a grid layout with 2 columns3. Add a timestamp field to each contactAdvanced Adapter PatternsUpdating Data Efficiently


# Page 14

```javapublic class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;        // Add a single item    public void addContact(Contact contact) {        contacts.add(contact);        notifyItemInserted(contacts.size() - 1);    }        // Add item at specific position    public void addContact(int position, Contact contact) {        contacts.add(position, contact);        notifyItemInserted(position);    }        // Remove item    public void removeContact(int position) {        contacts.remove(position);        notifyItemRemoved(position);    }        // Update item    public void updateContact(int position, Contact contact) {        contacts.set(position, contact);        notifyItemChanged(position);    }        // Replace entire dataset    public void setContacts(List<Contact> newContacts) {        contacts.clear();        contacts.addAll(newContacts);        notifyDataSetChanged(); // Not efficient for large lists!    }        // Move item    public void moveContact(int fromPosition, int toPosition) {        Contact contact = contacts.remove(fromPosition);        contacts.add(toPosition, contact);        notifyItemMoved(fromPosition, toPosition);    }


# Page 15

}
```
**Important: ** Use specific notify methods instead of `notifyDataSetChanged() ` for better performance.
```java// 
❌
 BAD - Redraws everythingadapter.notifyDataSetChanged();// 
✅
 GOOD - Only animates changed itemadapter.notifyItemChanged(position);adapter.notifyItemInserted(position);adapter.notifyItemRemoved(position);adapter.notifyItemRangeChanged(startPosition, itemCount);
```Immutable Data Pattern
```javapublic class ImmutableContactsAdapter extends RecyclerView.Adapter<ImmutableContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;        public ImmutableContactsAdapter(List<Contact> contacts) {        // Create defensive copy        this.contacts = new ArrayList<>(contacts);    }        // Return new list instead of mutating    public void setContacts(List<Contact> newContacts) {        this.contacts = new ArrayList<>(newContacts);        notifyDataSetChanged();    }        // For better performance, use DiffUtil (covered next)}
```
**Question: ** Why might immutable data be safer? What problems could arise from modifying the list 


# Page 16

while RecyclerView is drawing?DiffUtil for Efficient UpdatesDiffUtil calculates the difference between two lists and dispatches precise update operations.Why DiffUtil?
```java// Without DiffUtil - inefficientpublic void updateContacts(List<Contact> newContacts) {    contacts = newContacts;    notifyDataSetChanged(); // Redraws EVERYTHING}// With DiffUtil - efficientpublic void updateContacts(List<Contact> newContacts) {    DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(        new ContactDiffCallback(contacts, newContacts)    );    contacts = newContacts;    diffResult.dispatchUpdatesTo(this); // Only updates what changed!}
```Implementing DiffUtil
```javapublic class ContactDiffCallback extends DiffUtil.Callback {        private List<Contact> oldList;    private List<Contact> newList;        public ContactDiffCallback(List<Contact> oldList, List<Contact> newList) {        this.oldList = oldList;        this.newList = newList;    }


# Page 17

        @Override    public int getOldListSize() {        return oldList.size();    }        @Override    public int getNewListSize() {        return newList.size();    }        @Override    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {        // Check if items represent same object (e.g., same ID)        return oldList.get(oldItemPosition).getId() ==                newList.get(newItemPosition).getId();    }        @Override    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {        // Check if item contents are the same        Contact oldContact = oldList.get(oldItemPosition);        Contact newContact = newList.get(newItemPosition);                return oldContact.getName().equals(newContact.getName()) &&               oldContact.getPhoneNumber().equals(newContact.getPhoneNumber());    }        @Override    public Object getChangePayload(int oldItemPosition, int newItemPosition) {        // Return object describing what changed (optional but powerful)        Contact oldContact = oldList.get(oldItemPosition);        Contact newContact = newList.get(newItemPosition);                Bundle diff = new Bundle();        if (!oldContact.getName().equals(newContact.getName())) {            diff.putString("name", newContact.getName());        }        if (!oldContact.getPhoneNumber().equals(newContact.getPhoneNumber())) {            diff.putString("phone", newContact.getPhoneNumber());


# Page 18

        }                return diff.size() == 0 ? null : diff;    }}
```Using DiffUtil in Adapter
```javapublic class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;        public void updateContacts(List<Contact> newContacts) {        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(            new ContactDiffCallback(contacts, newContacts)        );                contacts = new ArrayList<>(newContacts);        diffResult.dispatchUpdatesTo(this);    }        @Override    public void onBindViewHolder(ContactViewHolder holder, int position, List<Object> payloads) {        if (payloads.isEmpty()) {            // Full bind            super.onBindViewHolder(holder, position, payloads);        } else {            // Partial update using payload            Bundle diff = (Bundle) payloads.get(0);                        if (diff.containsKey("name")) {                holder.nameText.setText(diff.getString("name"));            }            if (diff.containsKey("phone")) {                holder.phoneText.setText(diff.getString("phone"));            }        }    }


# Page 19

        // ... rest of adapter}
```ListAdapter - DiffUtil Made EasyFor even simpler code, use `ListAdapter `:
```javapublic class ContactsListAdapter extends ListAdapter<Contact, ContactsListAdapter.ContactViewHolder> {        // Define diff callback    private static final DiffUtil.ItemCallback<Contact> DIFF_CALLBACK =         new DiffUtil.ItemCallback<Contact>() {            @Override            public boolean areItemsTheSame(Contact oldItem, Contact newItem) {                return oldItem.getId() == newItem.getId();            }                        @Override            public boolean areContentsTheSame(Contact oldItem, Contact newItem) {                return oldItem.equals(newItem);            }        };        public ContactsListAdapter() {        super(DIFF_CALLBACK);    }        @Override    public ContactViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        View view = LayoutInflater.from(parent.getContext())                .inflate(R.layout.item_contact, parent, false);        return new ContactViewHolder(view);    }        @Override    public void onBindViewHolder(ContactViewHolder holder, int position) {


# Page 20

        Contact contact = getItem(position); // Note: getItem(), not contacts.get()        holder.bind(contact);    }        // ViewHolder...}// Usage in Activityadapter.submitList(newContactsList); // DiffUtil automatically applied!
```
**Performance Note: ** DiffUtil runs on background thread with `ListAdapter `, keeping UI smooth.
**Try This: ** Modify your contacts app to use ListAdapter. Add a button that shuffles the contacts - notice how smooth the updates are!Item Decorations and DividersItemDecoration adds visual elements around or between items.Simple Divider
```java// Built-in dividerDividerItemDecoration divider = new DividerItemDecoration(    this,     DividerItemDecoration.VERTICAL);recyclerView.addItemDecoration(divider);
```Custom Divider
```javapublic class SimpleDivider extends RecyclerView.ItemDecoration {    


# Page 21

    private Drawable divider;        public SimpleDivider(Context context) {        divider = ContextCompat.getDrawable(context, R.drawable.divider);    }        @Override    public void onDraw(Canvas canvas, RecyclerView parent, RecyclerView.State state) {        int left = parent.getPaddingLeft();        int right = parent.getWidth() - parent.getPaddingRight();                int childCount = parent.getChildCount();        for (int i = 0; i < childCount - 1; i++) {            View child = parent.getChildAt(i);                        RecyclerView.LayoutParams params =                 (RecyclerView.LayoutParams) child.getLayoutParams();                        int top = child.getBottom() + params.bottomMargin;            int bottom = top + divider.getIntrinsicHeight();                        divider.setBounds(left, top, right, bottom);            divider.draw(canvas);        }    }}// UsagerecyclerView.addItemDecoration(new SimpleDivider(this));
```Item Spacing
```javapublic class SpacingItemDecoration extends RecyclerView.ItemDecoration {        private int spacing;        public SpacingItemDecoration(int spacing) {        this.spacing = spacing;    }


# Page 22

        @Override    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,                                RecyclerView.State state) {        // Add spacing to all sides        outRect.left = spacing;        outRect.right = spacing;        outRect.top = spacing;        outRect.bottom = spacing;    }}// Usageint spacingInPixels = getResources().getDimensionPixelSize(R.dimen.spacing_medium);recyclerView.addItemDecoration(new SpacingItemDecoration(spacingInPixels));
```Grid Spacing (Equal Spacing)
```javapublic class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {        private int spanCount;    private int spacing;    private boolean includeEdge;        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {        this.spanCount = spanCount;        this.spacing = spacing;        this.includeEdge = includeEdge;    }        @Override    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,                                RecyclerView.State state) {        int position = parent.getChildAdapterPosition(view);        int column = position % spanCount;                if (includeEdge) {            outRect.left = spacing - column * spacing / spanCount;


# Page 23

            outRect.right = (column + 1) * spacing / spanCount;                        if (position < spanCount) {                outRect.top = spacing;            }            outRect.bottom = spacing;        } else {            outRect.left = column * spacing / spanCount;            outRect.right = spacing - (column + 1) * spacing / spanCount;                        if (position >= spanCount) {                outRect.top = spacing;            }        }    }}// Usage for 2-column gridrecyclerView.addItemDecoration(new GridSpacingItemDecoration(2, 16, true));
```
**Challenge: ** Create a header decoration that draws a sticky header for grouped items.Click Handling and User InteractionsBasic Click Handling
```javapublic class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;    private OnItemClickListener listener;        // Interface for click events    public interface OnItemClickListener {        void onItemClick(Contact contact, int position);        void onItemLongClick(Contact contact, int position);


# Page 24

    }        public void setOnItemClickListener(OnItemClickListener listener) {        this.listener = listener;    }        @Override    public ContactViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        View view = LayoutInflater.from(parent.getContext())                .inflate(R.layout.item_contact, parent, false);        return new ContactViewHolder(view, listener);    }        @Override    public void onBindViewHolder(ContactViewHolder holder, int position) {        holder.bind(contacts.get(position), position);    }        static class ContactViewHolder extends RecyclerView.ViewHolder {                TextView nameText;        TextView phoneText;                ContactViewHolder(View itemView, OnItemClickListener listener) {            super(itemView);                        nameText = itemView.findViewById(R.id.nameText);            phoneText = itemView.findViewById(R.id.phoneText);        }                void bind(Contact contact, int position) {            nameText.setText(contact.getName());            phoneText.setText(contact.getPhoneNumber());                        // Set click listener            itemView.setOnClickListener(v -> {                if (listener != null) {                    listener.onItemClick(contact, position);                }            });                        // Set long click listener


# Page 25

            itemView.setOnLongClickListener(v -> {                if (listener != null) {                    listener.onItemLongClick(contact, position);                }                return true;            });        }    }}// Usage in Activityadapter.setOnItemClickListener(new ContactsAdapter.OnItemClickListener() {    @Override    public void onItemClick(Contact contact, int position) {        Toast.makeText(MainActivity.this,             "Clicked: " + contact.getName(),             Toast.LENGTH_SHORT).show();    }        @Override    public void onItemLongClick(Contact contact, int position) {        // Show context menu or delete dialog        showDeleteDialog(contact, position);    }});
```Multiple Click Targets
```javastatic class ContactViewHolder extends RecyclerView.ViewHolder {        TextView nameText;    TextView phoneText;    ImageButton callButton;    ImageButton messageButton;        void bind(Contact contact, int position, OnItemClickListener listener) {        nameText.setText(contact.getName());        phoneText.setText(contact.getPhoneNumber());                // Whole item click


# Page 26

        itemView.setOnClickListener(v -> {            if (listener != null) {                listener.onItemClick(contact, position);            }        });                // Call button click        callButton.setOnClickListener(v -> {            if (listener != null) {                listener.onCallClick(contact);            }        });                // Message button click        messageButton.setOnClickListener(v -> {            if (listener != null) {                listener.onMessageClick(contact);            }        });    }}public interface OnItemClickListener {    void onItemClick(Contact contact, int position);    void onCallClick(Contact contact);    void onMessageClick(Contact contact);}
```Selection and Multi-Select
```javapublic class SelectableContactsAdapter extends RecyclerView.Adapter<SelectableContactsAdapter.ContactViewHolder> {        private List<Contact> contacts;    private Set<Integer> selectedPositions = new HashSet<>();    private boolean isSelectionMode = false;        public void toggleSelection(int position) {        if (selectedPositions.contains(position)) {            selectedPositions.remove(position);


# Page 27

        } else {            selectedPositions.add(position);        }        notifyItemChanged(position);                if (selectedPositions.isEmpty()) {            isSelectionMode = false;        }    }        public void clearSelections() {        selectedPositions.clear();        isSelectionMode = false;        notifyDataSetChanged();    }        public List<Contact> getSelectedContacts() {        List<Contact> selected = new ArrayList<>();        for (int position : selectedPositions) {            selected.add(contacts.get(position));        }        return selected;    }        @Override    public void onBindViewHolder(ContactViewHolder holder, int position) {        Contact contact = contacts.get(position);        boolean isSelected = selectedPositions.contains(position);                holder.bind(contact, isSelected);                holder.itemView.setOnClickListener(v -> {            if (isSelectionMode) {                toggleSelection(position);            } else {                // Normal click action                openContactDetail(contact);            }        });                holder.itemView.setOnLongClickListener(v -> {            isSelectionMode = true;            toggleSelection(position);


# Page 28

            return true;        });    }        static class ContactViewHolder extends RecyclerView.ViewHolder {                TextView nameText;        View selectedOverlay;                void bind(Contact contact, boolean isSelected) {            nameText.setText(contact.getName());            selectedOverlay.setVisibility(isSelected ? View.VISIBLE : View.GONE);            itemView.setActivated(isSelected);        }    }}
```
**Exercise: ** Implement a shopping cart where users can select multiple products and see the total price update in real-time.Multiple View TypesDifferent items can have different layouts in the same RecyclerView.Use Case: Chat App with Sent/Received Messages
```javapublic class Message {    public static final int TYPE_SENT = 1;    public static final int TYPE_RECEIVED = 2;        private String content;    private int type;    private long timestamp;        public Message(String content, int type, long timestamp) {


# Page 29

        this.content = content;        this.type = type;        this.timestamp = timestamp;    }        public int getType() { return type; }    public String getContent() { return content; }    public long getTimestamp() { return timestamp; }}public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {        private List<Message> messages;        @Override    public int getItemViewType(int position) {        return messages.get(position).getType();    }        @Override    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        LayoutInflater inflater = LayoutInflater.from(parent.getContext());                if (viewType == Message.TYPE_SENT) {            View view = inflater.inflate(R.layout.item_message_sent, parent, false);            return new SentMessageViewHolder(view);        } else {            View view = inflater.inflate(R.layout.item_message_received, parent, false);            return new ReceivedMessageViewHolder(view);        }    }        @Override    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {        Message message = messages.get(position);                if (holder instanceof SentMessageViewHolder) {            ((SentMessageViewHolder) holder).bind(message);


# Page 30

        } else if (holder instanceof ReceivedMessageViewHolder) {            ((ReceivedMessageViewHolder) holder).bind(message);        }    }        @Override    public int getItemCount() {        return messages.size();    }        // Sent message ViewHolder    static class SentMessageViewHolder extends RecyclerView.ViewHolder {        TextView messageText;        TextView timeText;                SentMessageViewHolder(View itemView) {            super(itemView);            messageText = itemView.findViewById(R.id.messageText);            timeText = itemView.findViewById(R.id.timeText);        }                void bind(Message message) {            messageText.setText(message.getContent());            timeText.setText(formatTime(message.getTimestamp()));        }                private String formatTime(long timestamp) {            return new SimpleDateFormat("HH:mm", Locale.getDefault())                    .format(new Date(timestamp));        }    }        // Received message ViewHolder    static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {        TextView messageText;        TextView timeText;        ImageView avatarImage;                ReceivedMessageViewHolder(View itemView) {            super(itemView);            messageText = itemView.findViewById(R.id.messageText);            timeText = itemView.findViewById(R.id.timeText);            avatarImage = itemView.findViewById(R.id.avatarImage);


# Page 31

        }                void bind(Message message) {            messageText.setText(message.getContent());            timeText.setText(formatTime(message.getTimestamp()));            // Load avatar        }                private String formatTime(long timestamp) {            return new SimpleDateFormat("HH:mm", Locale.getDefault())                    .format(new Date(timestamp));        }    }}
```Complex Multi-Type Example: News Feed
```javapublic class FeedItem {    public static final int TYPE_TEXT = 1;    public static final int TYPE_IMAGE = 2;    public static final int TYPE_VIDEO = 3;    public static final int TYPE_AD = 4;        private int type;    // Common fields    private String title;    private String content;    // Type-specific fields    private String imageUrl;    private String videoUrl;        // Constructor and getters...}public class FeedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {        private List<FeedItem> items;        @Override


# Page 32

    public int getItemViewType(int position) {        return items.get(position).getType();    }        @Override    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        LayoutInflater inflater = LayoutInflater.from(parent.getContext());                switch (viewType) {            case FeedItem.TYPE_TEXT:                return new TextViewHolder(                    inflater.inflate(R.layout.item_text, parent, false));                        case FeedItem.TYPE_IMAGE:                return new ImageViewHolder(                    inflater.inflate(R.layout.item_image, parent, false));                        case FeedItem.TYPE_VIDEO:                return new VideoViewHolder(                    inflater.inflate(R.layout.item_video, parent, false));                        case FeedItem.TYPE_AD:                return new AdViewHolder(                    inflater.inflate(R.layout.item_ad, parent, false));                        default:                throw new IllegalArgumentException("Unknown view type: " + viewType);        }    }        @Override    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {        FeedItem item = items.get(position);                if (holder instanceof TextViewHolder) {            ((TextViewHolder) holder).bind(item);        } else if (holder instanceof ImageViewHolder) {            ((ImageViewHolder) holder).bind(item);        } else if (holder instanceof VideoViewHolder) {            ((VideoViewHolder) holder).bind(item);


# Page 33

        } else if (holder instanceof AdViewHolder) {            ((AdViewHolder) holder).bind(item);        }    }        // ViewHolder classes...}
```
**Best Practice: ** Use sealed classes or enums to manage view types safely and avoid magic numbers.RecyclerView AnimationsBuilt-in Item Animations
```java// Default animatorrecyclerView.setItemAnimator(new DefaultItemAnimator());// Custom animation durationDefaultItemAnimator animator = new DefaultItemAnimator();animator.setAddDuration(300);animator.setRemoveDuration(300);animator.setMoveDuration(300);animator.setChangeDuration(300);recyclerView.setItemAnimator(animator);// Disable animationsrecyclerView.setItemAnimator(null);
```Custom Item Animator
```javapublic class FadeInAnimator extends DefaultItemAnimator {        @Override


# Page 34

    public boolean animateAdd(RecyclerView.ViewHolder holder) {        // Fade in animation        holder.itemView.setAlpha(0f);        holder.itemView.animate()                .alpha(1f)                .setDuration(getAddDuration())                .setListener(new AnimatorListenerAdapter() {                    @Override                    public void onAnimationEnd(Animator animation) {                        dispatchAddFinished(holder);                    }                })                .start();        return true;    }        @Override    public boolean animateRemove(RecyclerView.ViewHolder holder) {        // Fade out and slide animation        holder.itemView.animate()                .alpha(0f)                .translationX(holder.itemView.getWidth())                .setDuration(getRemoveDuration())                .setListener(new AnimatorListenerAdapter() {                    @Override                    public void onAnimationEnd(Animator animation) {                        dispatchRemoveFinished(holder);                    }                })                .start();        return true;    }}// UsagerecyclerView.setItemAnimator(new FadeInAnimator());
```Animating Individual Items
```javapublic class AnimatingAdapter extends 


# Page 35

RecyclerView.Adapter<AnimatingAdapter.ViewHolder> {        private int lastPosition = -1;        @Override    public void onBindViewHolder(ViewHolder holder, int position) {        Contact contact = contacts.get(position);        holder.bind(contact);                // Animate items as they appear        setAnimation(holder.itemView, position);    }        private void setAnimation(View viewToAnimate, int position) {        // Only animate if this is a new position        if (position > lastPosition) {            // Slide from bottom animation            Animation animation = AnimationUtils.loadAnimation(                viewToAnimate.getContext(),                 R.anim.slide_from_bottom            );            viewToAnimate.startAnimation(animation);            lastPosition = position;        }    }        @Override    public void onViewDetachedFromWindow(ViewHolder holder) {        super.onViewDetachedFromWindow(holder);        holder.itemView.clearAnimation();    }}
```res/anim/slide_from_bottom.xml:
```xml<?xml version="1.0" encoding="utf-8"?><set xmlns:android="http://schemas.android.com/apk/res/android"    android:duration="300">        <translate        android:fromYDelta="50%p"        android:toYDelta="0" />


# Page 36

        <alpha        android:fromAlpha="0.0"        android:toAlpha="1.0" /></set>
```Swipe to Delete Animation
```javapublic class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {        private ContactsAdapter adapter;    private Drawable deleteIcon;    private ColorDrawable background;        public SwipeToDeleteCallback(Context context, ContactsAdapter adapter) {        super(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);        this.adapter = adapter;        deleteIcon = ContextCompat.getDrawable(context, R.drawable.ic_delete);        background = new ColorDrawable(Color.RED);    }        @Override    public boolean onMove(RecyclerView recyclerView,                          RecyclerView.ViewHolder viewHolder,                          RecyclerView.ViewHolder target) {        return false; // We don't support moving    }        @Override    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {        int position = viewHolder.getAdapterPosition();        adapter.removeContact(position);    }        @Override    public void onChildDraw(Canvas c, RecyclerView recyclerView,                            RecyclerView.ViewHolder viewHolder,                           float dX, float dY, int actionState, boolean isCurrentlyActive) {        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, 


# Page 37

isCurrentlyActive);                View itemView = viewHolder.itemView;        int backgroundCornerOffset = 20;                if (dX > 0) { // Swiping right            background.setBounds(                itemView.getLeft(),                itemView.getTop(),                itemView.getLeft() + ((int) dX) + backgroundCornerOffset,                itemView.getBottom()            );        } else if (dX < 0) { // Swiping left            background.setBounds(                itemView.getRight() + ((int) dX) - backgroundCornerOffset,                itemView.getTop(),                itemView.getRight(),                itemView.getBottom()            );        }                background.draw(c);                // Draw delete icon        int iconMargin = (itemView.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;        int iconTop = itemView.getTop() + iconMargin;        int iconBottom = iconTop + deleteIcon.getIntrinsicHeight();                if (dX > 0) {            int iconLeft = itemView.getLeft() + iconMargin;            int iconRight = iconLeft + deleteIcon.getIntrinsicWidth();            deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);        } else if (dX < 0) {            int iconRight = itemView.getRight() - iconMargin;            int iconLeft = iconRight - deleteIcon.getIntrinsicWidth();            deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);        }                deleteIcon.draw(c);    }}


# Page 38

// UsageItemTouchHelper itemTouchHelper = new ItemTouchHelper(    new SwipeToDeleteCallback(this, adapter));itemTouchHelper.attachToRecyclerView(recyclerView);
```
**Try This: ** Implement swipe to archive (left) and swipe to delete (right) with different colors.Performance OptimizationViewHolder Pattern Best Practices
```java// 
✅
 GOOD - Find views once in constructorstatic class GoodViewHolder extends RecyclerView.ViewHolder {    TextView titleText;    ImageView iconImage;        GoodViewHolder(View itemView) {        super(itemView);        titleText = itemView.findViewById(R.id.titleText);        iconImage = itemView.findViewById(R.id.iconImage);    }        void bind(Item item) {        titleText.setText(item.getTitle());        iconImage.setImageResource(item.getIconRes());    }}// 
❌
 BAD - Finding views in bindstatic class BadViewHolder extends RecyclerView.ViewHolder {    BadViewHolder(View itemView) {        super(itemView);    }        void bind(Item item) {


# Page 39

        // Called EVERY time - SLOW!        TextView titleText = itemView.findViewById(R.id.titleText);        ImageView iconImage = itemView.findViewById(R.id.iconImage);                titleText.setText(item.getTitle());        iconImage.setImageResource(item.getIconRes());    }}
```setHasFixedSize()
```java// If RecyclerView size won't changerecyclerView.setHasFixedSize(true);// Improves performance by skipping size recalculation
```RecyclerView Pool
```java// Share ViewHolder pool between RecyclerViewsRecyclerView.RecycledViewPool sharedPool = new RecyclerView.RecycledViewPool();sharedPool.setMaxRecycledViews(0, 20);recyclerView1.setRecycledViewPool(sharedPool);recyclerView2.setRecycledViewPool(sharedPool);
```Prefetching and Caching
```java// Set item prefetch count (default is 2)LinearLayoutManager layoutManager = new LinearLayoutManager(this);layoutManager.setItemPrefetchEnabled(true);layoutManager.setInitialPrefetchItemCount(4);recyclerView.setLayoutManager(layoutManager);


# Page 40

// Increase view cache sizerecyclerView.setItemViewCacheSize(20); // Default is 2// Set RecycledViewPool size per view typerecyclerView.getRecycledViewPool().setMaxRecycledViews(VIEW_TYPE_NORMAL, 20);
```Avoid Creating Objects in onBindViewHolder
```java// 
❌
 BAD - Creates new objects every bind@Overridepublic void onBindViewHolder(ViewHolder holder, int position) {    Item item = items.get(position);        // Creating new SimpleDateFormat every time - SLOW!    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());    holder.dateText.setText(sdf.format(item.getDate()));        // Creating new SpannableString every time - SLOW!    SpannableString spannable = new SpannableString(item.getText());    spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, 5, 0);    holder.textView.setText(spannable);}// 
✅
 GOOD - Reuse objectsprivate SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());@Overridepublic void onBindViewHolder(ViewHolder holder, int position) {    Item item = items.get(position);        // Reuse formatter    holder.dateText.setText(dateFormat.format(item.getDate()));        // Or preprocess data before binding    holder.textView.setText(item.getFormattedText());}
```


# Page 41

Optimize Image Loading
```java@Overridepublic void onBindViewHolder(ViewHolder holder, int position) {    Item item = items.get(position);        // 
✅
 Use image loading library with caching    Glide.with(holder.itemView.getContext())        .load(item.getImageUrl())        .placeholder(R.drawable.placeholder)        .into(holder.imageView);        // 
❌
 Don't load directly    // new DownloadImageTask(holder.imageView).execute(item.getImageUrl());}
```Nested RecyclerViews
```java// Outer RecyclerView (vertical list of categories)public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {        private RecyclerView.RecycledViewPool sharedPool = new RecyclerView.RecycledViewPool();        static class CategoryViewHolder extends RecyclerView.ViewHolder {        RecyclerView itemsRecyclerView;                CategoryViewHolder(View itemView) {            super(itemView);            itemsRecyclerView = itemView.findViewById(R.id.itemsRecyclerView);                        // Optimize nested RecyclerView            itemsRecyclerView.setHasFixedSize(true);            itemsRecyclerView.setNestedScrollingEnabled(false);                        LinearLayoutManager layoutManager = new LinearLayoutManager(                itemView.getContext(),                 LinearLayoutManager.HORIZONTAL, 


# Page 42

                false            );            itemsRecyclerView.setLayoutManager(layoutManager);        }    }        @Override    public void onBindViewHolder(CategoryViewHolder holder, int position) {        Category category = categories.get(position);                // Share RecycledViewPool for better performance        holder.itemsRecyclerView.setRecycledViewPool(sharedPool);                ItemsAdapter adapter = new ItemsAdapter(category.getItems());        holder.itemsRecyclerView.setAdapter(adapter);    }}
```Payload Updates for Partial Binding
```javapublic class OptimizedAdapter extends RecyclerView.Adapter<OptimizedAdapter.ViewHolder> {        public static final String PAYLOAD_TITLE = "title";    public static final String PAYLOAD_DESCRIPTION = "description";        public void updateItemTitle(int position, String newTitle) {        items.get(position).setTitle(newTitle);        notifyItemChanged(position, PAYLOAD_TITLE);    }        @Override    public void onBindViewHolder(ViewHolder holder, int position, List<Object> payloads) {        if (payloads.isEmpty()) {            // Full bind            onBindViewHolder(holder, position);        } else {            // Partial update            for (Object payload : payloads) {


# Page 43

                if (payload.equals(PAYLOAD_TITLE)) {                    holder.titleText.setText(items.get(position).getTitle());                } else if (payload.equals(PAYLOAD_DESCRIPTION)) {                    holder.descriptionText.setText(items.get(position).getDescription());                }            }        }    }}
```
**Performance Checklist: **✓ Use ViewHolder pattern correctly✓ Don't create objects in onBindViewHolder✓ Use DiffUtil or ListAdapter for updates✓ Enable setHasFixedSize() when possible✓ Use payload updates for partial changes✓ Optimize image loading with Glide/Picasso✓ Set appropriate view cache sizes✓ Profile with Android ProfilerSummaryKey Concepts Mastered
**1. RecyclerView Architecture **View recycling mechanismSeparation of concerns (Adapter, ViewHolder, LayoutManager)Memory efficiency through view reuse
**2. Core Components **
```java// ViewHolder - Caches view referencesstatic class ViewHolder extends RecyclerView.ViewHolder {    // Find views ONCE


# Page 44

}// Adapter - Manages data and binds to viewspublic class MyAdapter extends RecyclerView.Adapter<ViewHolder> {    // onCreateViewHolder, onBindViewHolder, getItemCount}// LayoutManager - Positions itemsrecyclerView.setLayoutManager(new LinearLayoutManager(context));
```
**3. Advanced Features **DiffUtil and ListAdapter for efficient updatesMultiple view types for complex layoutsItem decorations for dividers and spacingClick handling and selectionAnimations and transitions
**4. Performance Optimization **Proper ViewHolder implementationObject reuse in onBindViewHolderView caching and prefetchingPayload updates for partial bindingNested RecyclerView optimizationBest Practices Checklist
```java// ✓ Always use ViewHolder patternstatic class ViewHolder extends RecyclerView.ViewHolder {    // Cache views here}// ✓ Use ListAdapter for automatic DiffUtilpublic class MyAdapter extends ListAdapter<Item, ViewHolder> {    // submitList() handles updates efficiently}// ✓ Specific notify methods, not notifyDataSetChanged()notifyItemChanged(position);


# Page 45

notifyItemInserted(position);notifyItemRemoved(position);// ✓ Set fixed size when RecyclerView size won't changerecyclerView.setHasFixedSize(true);// ✓ Handle clicks properlyinterface OnItemClickListener {    void onItemClick(Item item, int position);}// ✓ Clean up in onViewRecycled@Overridepublic void onViewRecycled(ViewHolder holder) {    super.onViewRecycled(holder);    // Cancel image loading, clear listeners, etc.}
```Common Mistakes to Avoid
**1. findViewById in onBindViewHolder **
```java// 
❌
 WRONG - Called repeatedlyvoid bind(Item item) {    TextView text = itemView.findViewById(R.id.text);    text.setText(item.getTitle());}// 
✅
 CORRECT - Found in constructor
```
**2. Not using DiffUtil for large updates **
```java// 
❌
 SLOW - Redraws everythingadapter.notifyDataSetChanged();// 
✅
 FAST - Only updates changed itemsadapter.submitList(newList);
```


# Page 46

**3. Memory leaks from listeners **
```java// 
❌
 LEAK - Activity reference helditemView.setOnClickListener(v -> {    startActivity(new Intent(activity, DetailActivity.class));});// 
✅
 SAFE - Use interface callback
```
**4. Creating objects in onBindViewHolder **
```java// 
❌
 INEFFICIENTSimpleDateFormat sdf = new SimpleDateFormat("...");// 
✅
 EFFICIENT - Create once, reuse
```Practice Projects
**1. Shopping Cart **Product list with add to cartMultiple view types (header, product, footer)Selection mode for bulk actionsSwipe to remove items
**2. Social Media Feed **Different post types (text, image, video)Like/comment interactionsInfinite scrollingSmooth animations
**3. File Explorer **Folders and files with different layoutsGrid/List toggleMulti-select with action modeSort and filter options


# Page 47

**4. Chat Application **Sent/received message typesAuto-scroll to bottomLoad more on scroll upTimestamp groupingSelf-Check QuestionsBefore moving forward, can you answer these?1. How does view recycling work? What's the advantage?2. When is `onCreateViewHolder() ` called vs `onBindViewHolder() `?3. What's the difference between `notifyDataSetChanged() ` and `notifyItemChanged() `?4. How does DiffUtil improve performance?5. What's the purpose of `getItemViewType() `?6. How do you handle clicks on specific views within an item?7. What performance optimizations should you always consider?8. How do you implement swipe to delete?Next Steps
**Topics to Explore: **Paging Library for large datasetsData Binding with RecyclerViewKotlin Coroutines for async data loadingMVVM architecture with RecyclerViewTesting RecyclerView adaptersAccessibility in RecyclerView
**Advanced Challenges: **Build an infinite scroll with paginationImplement drag and drop reorderingCreate a Pinterest-like staggered gridBuild a complex multi-type feed like TwitterOptimize for 10,000+ items with smooth scrolling


# Page 48

End of RecyclerView Module
**Remember: ** RecyclerView is about efficiency. Always think: "Am I creating unnecessary objects? Am I doing work that could be cached?"The best RecyclerView implementations are those where users don't even notice the list is being recycled - it just feels smooth and responsive.
**Happy Coding! ** 
#