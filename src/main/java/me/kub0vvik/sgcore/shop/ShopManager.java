package me.kub0vvik.sgcore.shop;

import me.kub0vvik.sgcore.Sgcore;
import me.kub0vvik.sgcore.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.Base64;

public final class ShopManager {
    private final Sgcore plugin;
    private final File file;
    private YamlConfiguration cfg;
    private final String db;

    public ShopManager(Sgcore plugin) {
        this.plugin=plugin;
        this.file=new File(plugin.getDataFolder(), "shop.yml");
        this.db="jdbc:sqlite:"+new File(plugin.getDataFolder(), "economy.db").getAbsolutePath();
        load(); initDatabase();
    }
    public void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        if (!file.exists()) plugin.saveResource("shop.yml", false);
        cfg=YamlConfiguration.loadConfiguration(file);
    }
    private Connection connect() throws SQLException { return DriverManager.getConnection(db); }
    private void initDatabase() {
        try (Connection c=connect(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS economy (uuid TEXT PRIMARY KEY, balance REAL NOT NULL DEFAULT 0, earned REAL NOT NULL DEFAULT 0, spent REAL NOT NULL DEFAULT 0, sold INTEGER NOT NULL DEFAULT 0, bought INTEGER NOT NULL DEFAULT 0)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS economy_transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, uuid TEXT NOT NULL, type TEXT NOT NULL, amount REAL NOT NULL, details TEXT, created_at INTEGER NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS market (id INTEGER PRIMARY KEY AUTOINCREMENT, seller TEXT NOT NULL, seller_name TEXT NOT NULL, item TEXT NOT NULL, price REAL NOT NULL, created_at INTEGER NOT NULL)");
        } catch (SQLException e) { plugin.getLogger().severe("Economy DB: "+e.getMessage()); }
    }
    private void ensure(Connection c, UUID uuid) throws SQLException {
        try (PreparedStatement p=c.prepareStatement("INSERT OR IGNORE INTO economy(uuid,balance) VALUES(?,?)")) { p.setString(1,uuid.toString()); p.setDouble(2,cfg.getDouble("economy.starting-balance",0)); p.executeUpdate(); }
    }
    public double balance(UUID uuid) { try(Connection c=connect()){ensure(c,uuid);try(PreparedStatement p=c.prepareStatement("SELECT balance FROM economy WHERE uuid=?")){p.setString(1,uuid.toString());try(ResultSet r=p.executeQuery()){return r.next()?r.getDouble(1):0;}}}catch(SQLException e){plugin.getLogger().warning(e.getMessage());return 0;} }
    public boolean deposit(UUID uuid,double amount,String detail) { if(amount<=0)return false; return change(uuid,amount,"deposit",detail); }
    public boolean withdraw(UUID uuid,double amount,String detail) { if(amount<=0)return false; return change(uuid,-amount,"withdraw",detail); }
    private boolean change(UUID uuid,double delta,String type,String detail) {
        try(Connection c=connect()){c.setAutoCommit(false);ensure(c,uuid);double bal;
            try(PreparedStatement q=c.prepareStatement("SELECT balance FROM economy WHERE uuid=?")){q.setString(1,uuid.toString());try(ResultSet r=q.executeQuery()){bal=r.next()?r.getDouble(1):0;}}
            if(bal+delta < -0.000001){c.rollback();return false;}
            try(PreparedStatement p=c.prepareStatement("UPDATE economy SET balance=balance+?, earned=earned+?, spent=spent+? WHERE uuid=?")){p.setDouble(1,delta);p.setDouble(2,Math.max(0,delta));p.setDouble(3,Math.max(0,-delta));p.setString(4,uuid.toString());p.executeUpdate();}
            try(PreparedStatement p=c.prepareStatement("INSERT INTO economy_transactions(uuid,type,amount,details,created_at) VALUES(?,?,?,?,?)")){p.setString(1,uuid.toString());p.setString(2,type);p.setDouble(3,Math.abs(delta));p.setString(4,detail);p.setLong(5,System.currentTimeMillis());p.executeUpdate();}
            c.commit();return true;
        }catch(SQLException e){plugin.getLogger().warning("Economy update: "+e.getMessage());return false;}
    }
    public boolean pay(Player from, Player to,double amount){if(amount<=0||from.getUniqueId().equals(to.getUniqueId()))return false;try(Connection c=connect()){c.setAutoCommit(false);ensure(c,from.getUniqueId());ensure(c,to.getUniqueId());try(PreparedStatement q=c.prepareStatement("UPDATE economy SET balance=balance-?,spent=spent+? WHERE uuid=? AND balance>=?")){q.setDouble(1,amount);q.setDouble(2,amount);q.setString(3,from.getUniqueId().toString());q.setDouble(4,amount);if(q.executeUpdate()!=1){c.rollback();return false;}}try(PreparedStatement p=c.prepareStatement("UPDATE economy SET balance=balance+?,earned=earned+? WHERE uuid=?")){p.setDouble(1,amount);p.setDouble(2,amount);p.setString(3,to.getUniqueId().toString());p.executeUpdate();}transaction(c,from.getUniqueId(),"pay",amount,"Do: "+to.getName());transaction(c,to.getUniqueId(),"receive",amount,"Od: "+from.getName());c.commit();return true;}catch(SQLException e){plugin.getLogger().warning(e.getMessage());return false;}}
    private void transaction(Connection c,UUID u,String type,double amount,String detail)throws SQLException{try(PreparedStatement p=c.prepareStatement("INSERT INTO economy_transactions(uuid,type,amount,details,created_at) VALUES(?,?,?,?,?)")){p.setString(1,u.toString());p.setString(2,type);p.setDouble(3,amount);p.setString(4,detail);p.setLong(5,System.currentTimeMillis());p.executeUpdate();}}
    public String currency(){return cfg.getString("economy.currency-symbol","$");}
    public String money(double value){return String.format(Locale.US,"%,.2f",value)+currency();}
    public String msg(String key){return Utils.color(cfg.getString("messages."+key,""));}
    public String msg(String key,Map<String,String> ph){return Utils.color(Utils.replacePlaceholders(cfg.getString("messages."+key,""),ph));}
    public YamlConfiguration config(){return cfg;}
    public boolean enabled(){return cfg.getBoolean("settings.enabled",true);}
    public ItemStack item(ConfigurationSection s){if(s==null)return null;Material m=Material.matchMaterial(s.getString("material","STONE"));if(m==null||!m.isItem())return null;ItemStack it=new ItemStack(m,Math.max(1,Math.min(m.getMaxStackSize(),s.getInt("amount",1))));ItemMeta meta=it.getItemMeta();if(meta!=null){if(s.contains("name"))meta.setDisplayName(Utils.color(s.getString("name")));if(s.isList("lore"))meta.setLore(s.getStringList("lore").stream().map(Utils::color).toList());it.setItemMeta(meta);}return it;}
    public List<String> itemKeys(String path){ConfigurationSection s=cfg.getConfigurationSection(path);return s==null?List.of():new ArrayList<>(s.getKeys(false));}
    public ItemStack shopItem(String path){return item(cfg.getConfigurationSection(path));}
    public int slot(String path,int def){return cfg.getInt(path+".slot",def);}
    public double price(String path){return cfg.getDouble(path+".price",0);}
    public boolean buy(Player p,String path){ConfigurationSection s=cfg.getConfigurationSection(path);if(s==null)return false;ItemStack it=item(s);double price=s.getDouble("price",-1);if(it==null||price<0||!withdraw(p.getUniqueId(),price,"Sklep: "+s.getName()))return false;Map<Integer,ItemStack> left=p.getInventory().addItem(it);left.values().forEach(x->p.getWorld().dropItemNaturally(p.getLocation(),x));stat(p.getUniqueId(),"bought",1);return true;}
    public boolean sell(Player p,String path){ConfigurationSection s=cfg.getConfigurationSection(path);if(s==null)return false;Material mat=Material.matchMaterial(s.getString("material",""));double price=s.getDouble("price",-1);int amount=s.getInt("amount",1);if(mat==null||price<0||amount<1)return false;int count=0;for(ItemStack x:p.getInventory().getStorageContents())if(x!=null&&x.getType()==mat)count+=x.getAmount();if(count<amount)return false;int remove=amount;for(int i=0;i<p.getInventory().getStorageContents().length&&remove>0;i++){ItemStack x=p.getInventory().getItem(i);if(x==null||x.getType()!=mat)continue;int take=Math.min(remove,x.getAmount());x.setAmount(x.getAmount()-take);if(x.getAmount()<=0)p.getInventory().setItem(i,null);remove-=take;}deposit(p.getUniqueId(),price,"Sprzedaż: "+mat);stat(p.getUniqueId(),"sold",1);return true;}
    private void stat(UUID u,String column,int n){if(!List.of("sold","bought").contains(column))return;try(Connection c=connect()){ensure(c,u);try(PreparedStatement p=c.prepareStatement("UPDATE economy SET "+column+"="+column+"+? WHERE uuid=?")){p.setInt(1,n);p.setString(2,u.toString());p.executeUpdate();}}catch(SQLException ignored){}}
    public long createListing(Player p,double price){if(price<=0)return -1;try(Connection c=connect();PreparedStatement q=c.prepareStatement("SELECT COUNT(*) FROM market WHERE seller=?")){q.setString(1,p.getUniqueId().toString());try(ResultSet r=q.executeQuery()){if(r.next()&&r.getInt(1)>=cfg.getInt("market.max-active-listings",20))return -1;}}catch(SQLException e){return -1;}ItemStack hand=p.getInventory().getItemInMainHand();if(hand.getType().isAir())return -1;String data=encode(hand);try(Connection c=connect()){c.setAutoCommit(false);try(PreparedStatement ins=c.prepareStatement("INSERT INTO market(seller,seller_name,item,price,created_at) VALUES(?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ins.setString(1,p.getUniqueId().toString());ins.setString(2,p.getName());ins.setString(3,data);ins.setDouble(4,price);ins.setLong(5,System.currentTimeMillis());ins.executeUpdate();try(ResultSet keys=ins.getGeneratedKeys()){long id=keys.next()?keys.getLong(1):-1;c.commit();p.getInventory().setItemInMainHand(null);return id;}}}catch(SQLException e){plugin.getLogger().warning(e.getMessage());return -1;}}
    public record Listing(long id,UUID seller,String sellerName,ItemStack item,double price){}
    private void expireListings(){long hours=cfg.getLong("market.listing-expire-hours",0);if(hours<=0)return;try(Connection c=connect();PreparedStatement p=c.prepareStatement("DELETE FROM market WHERE created_at<?")){p.setLong(1,System.currentTimeMillis()-hours*3600000L);p.executeUpdate();}catch(SQLException ignored){}}
    public List<Listing> myListings(UUID uuid){expireListings();List<Listing> out=new ArrayList<>();try(Connection c=connect();PreparedStatement p=c.prepareStatement("SELECT * FROM market WHERE seller=? ORDER BY id DESC")){p.setString(1,uuid.toString());try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Listing(r.getLong("id"),UUID.fromString(r.getString("seller")),r.getString("seller_name"),decode(r.getString("item")),r.getDouble("price")));}}catch(SQLException e){plugin.getLogger().warning(e.getMessage());}return out;}
    public List<Listing> listings(int page,int size){expireListings();List<Listing> out=new ArrayList<>();try(Connection c=connect();PreparedStatement p=c.prepareStatement("SELECT * FROM market ORDER BY id DESC LIMIT ? OFFSET ?")){p.setInt(1,size);p.setInt(2,page*size);try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Listing(r.getLong("id"),UUID.fromString(r.getString("seller")),r.getString("seller_name"),decode(r.getString("item")),r.getDouble("price")));}}catch(SQLException e){plugin.getLogger().warning(e.getMessage());}return out;}
    public boolean buyListing(Player buyer,long id){try(Connection c=connect()){c.setAutoCommit(false);ensure(c,buyer.getUniqueId());String seller,item;double price;try(PreparedStatement q=c.prepareStatement("SELECT seller,item,price FROM market WHERE id=?")){q.setLong(1,id);try(ResultSet r=q.executeQuery()){if(!r.next()){c.rollback();return false;}seller=r.getString(1);item=r.getString(2);price=r.getDouble(3);}}double buyerBalance=0;try(PreparedStatement bq=c.prepareStatement("SELECT balance FROM economy WHERE uuid=?")){bq.setString(1,buyer.getUniqueId().toString());try(ResultSet br=bq.executeQuery()){if(br.next())buyerBalance=br.getDouble(1);}}if(seller.equals(buyer.getUniqueId().toString())||buyerBalance<price){c.rollback();return false;}try(PreparedStatement d=c.prepareStatement("DELETE FROM market WHERE id=?")){d.setLong(1,id);if(d.executeUpdate()!=1){c.rollback();return false;}}try(PreparedStatement w=c.prepareStatement("UPDATE economy SET balance=balance-?,spent=spent+? WHERE uuid=? AND balance>=?")){w.setDouble(1,price);w.setDouble(2,price);w.setString(3,buyer.getUniqueId().toString());w.setDouble(4,price);if(w.executeUpdate()!=1){c.rollback();return false;}}UUID sellerId=UUID.fromString(seller);ensure(c,sellerId);double fee=price*Math.max(0,Math.min(100,cfg.getDouble("market.fee-percent",0)))/100.0;try(PreparedStatement a=c.prepareStatement("UPDATE economy SET balance=balance+?,earned=earned+? WHERE uuid=?")){a.setDouble(1,price-fee);a.setDouble(2,price-fee);a.setString(3,seller);a.executeUpdate();}try(PreparedStatement bs=c.prepareStatement("UPDATE economy SET bought=bought+1 WHERE uuid=?")){bs.setString(1,buyer.getUniqueId().toString());bs.executeUpdate();}try(PreparedStatement ss=c.prepareStatement("UPDATE economy SET sold=sold+1 WHERE uuid=?")){ss.setString(1,seller);ss.executeUpdate();}transaction(c,buyer.getUniqueId(),"market-buy",price,"Oferta #"+id);transaction(c,sellerId,"market-sell",price-fee,"Oferta #"+id);c.commit();ItemStack bought=decode(item);Map<Integer,ItemStack> left=buyer.getInventory().addItem(bought);left.values().forEach(x->buyer.getWorld().dropItemNaturally(buyer.getLocation(),x));return true;}catch(SQLException e){plugin.getLogger().warning(e.getMessage());return false;}}
    public boolean cancelListing(Player p,long id){try(Connection c=connect();PreparedStatement q=c.prepareStatement("SELECT item FROM market WHERE id=? AND seller=?")){q.setLong(1,id);q.setString(2,p.getUniqueId().toString());String data;try(ResultSet r=q.executeQuery()){if(!r.next())return false;data=r.getString(1);}try(PreparedStatement d=c.prepareStatement("DELETE FROM market WHERE id=? AND seller=?")){d.setLong(1,id);d.setString(2,p.getUniqueId().toString());if(d.executeUpdate()!=1)return false;}Map<Integer,ItemStack> left=p.getInventory().addItem(decode(data));left.values().forEach(x->p.getWorld().dropItemNaturally(p.getLocation(),x));return true;}catch(SQLException e){return false;}}
    public List<String> stats(UUID u){List<String> out=new ArrayList<>();try(Connection c=connect();PreparedStatement p=c.prepareStatement("SELECT balance,earned,spent,sold,bought FROM economy WHERE uuid=?")){ensure(c,u);p.setString(1,u.toString());try(ResultSet r=p.executeQuery()){if(r.next()){out.add("balance="+r.getDouble(1));out.add("earned="+r.getDouble(2));out.add("spent="+r.getDouble(3));out.add("sold="+r.getInt(4));out.add("bought="+r.getInt(5));}}}catch(SQLException ignored){}return out;}
    public List<String> topBalances(int limit){List<String> out=new ArrayList<>();try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT uuid,balance FROM economy ORDER BY balance DESC LIMIT "+Math.max(1,limit))){while(r.next())out.add(Bukkit.getOfflinePlayer(UUID.fromString(r.getString(1))).getName()+"="+r.getDouble(2));}catch(SQLException ignored){}return out;}
    private String encode(ItemStack item){try(ByteArrayOutputStream b=new ByteArrayOutputStream();BukkitObjectOutputStream o=new BukkitObjectOutputStream(b)){o.writeObject(item);return Base64.getEncoder().encodeToString(b.toByteArray());}catch(IOException e){throw new IllegalStateException(e);}}
    private ItemStack decode(String data){try(ByteArrayInputStream b=new ByteArrayInputStream(Base64.getDecoder().decode(data));BukkitObjectInputStream i=new BukkitObjectInputStream(b)){return (ItemStack)i.readObject();}catch(Exception e){return new ItemStack(Material.BARRIER);}}
    public double sellAll(Player player) {
        ConfigurationSection section = cfg.getConfigurationSection("items.sell-ores");

        if (section == null) return 0.0;

        Map<Material, Double> prices = new LinkedHashMap<>();

        for (String key : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(key);
            if (item == null) continue;

            Material material = Material.matchMaterial(item.getString("material", ""));
            int amount = item.getInt("amount", 1);
            double price = item.getDouble("price", -1);

            if (material == null || amount < 1 || price < 0) continue;

            prices.putIfAbsent(material, price / amount);
        }

        Map<Material, Integer> toSell = new LinkedHashMap<>();
        double total = 0.0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null || item.getType().isAir()) continue;

            Double unitPrice = prices.get(item.getType());
            if (unitPrice == null) continue;

            toSell.merge(item.getType(), item.getAmount(), Integer::sum);
            total += item.getAmount() * unitPrice;
        }

        if (total <= 0 || toSell.isEmpty()) return 0.0;

        if (!deposit(player.getUniqueId(), total, "SellAll")) {
            return 0.0;
        }

        for (Map.Entry<Material, Integer> entry : toSell.entrySet()) {
            int remaining = entry.getValue();

            for (int slot = 0; slot < player.getInventory().getStorageContents().length && remaining > 0; slot++) {
                ItemStack item = player.getInventory().getItem(slot);

                if (item == null || item.getType() != entry.getKey()) continue;

                int remove = Math.min(remaining, item.getAmount());
                item.setAmount(item.getAmount() - remove);
                remaining -= remove;

                if (item.getAmount() <= 0) {
                    player.getInventory().setItem(slot, null);
                }
            }
        }

        stat(player.getUniqueId(), "sold", toSell.size());

        return total;
    }
}
