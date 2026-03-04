package com.lowLevelDesign.VendingMachine;

import lombok.Getter;
import lombok.Setter;

import java.util.*;

public class Main {
    public static void main(String[] args) {

    }
}


/*------------------------------------------Vending Machine-------------------------------------------*/


/*------------------Item----------------*/

enum ITEM_TYPE {
    SOFT_DRINK,
    WATER_DRINK,
    BISCUIT,
    CHIPS
}

enum COIN_TYPE {

    COIN_ONE(1),
    COIN_TWO(2),
    COIN_FIVE(5),
    COIN_TEN(10);
    @Getter

    private int value;
    COIN_TYPE(int value) {
        this.value = value;
    }
}

@Getter
@Setter
class Item {
    String id;
    ITEM_TYPE type;
    String name;
    double price;

    public  Item(){
        this.id = UUID.randomUUID().toString();
    }
}

/*------------------ItemSelf----------------*/

@Getter
class ItemSelf{
    List<Item> items;
    int code;
    boolean isSoldOut;

    public  ItemSelf(int code){
        this.items = new ArrayList<>();
        this.code = code;
        this.isSoldOut = false;
    }

    public void AddItem(Item item){
        System.out.println("Adding -"+item.id + "in itemSelf :"+this.code);
        this.items.add(item);
    }

    public void removeItem(Item item){
        System.out.println("Remove -"+item.id + "from itemSelf :"+this.code);
        this.items.remove(item);
        if(items.isEmpty()){
            this.isSoldOut = true;
        }
    }
    public Item getItem(){
        if(!isSoldOut){
            return items.getLast();
        }
        else{
            System.out.println("can not return any item as it is soldOut");
        }
        return null;
    }
}


/*------------------Inventory----------------*/

@Getter
@Setter
class Inventory{
    final Map<Integer, ItemSelf> inventory = new HashMap<>();
    int size;

    public Inventory(int size){
        this.size = size;
        setInventoryEmpty();
    }

    public void setInventoryEmpty(){
        int code = 101;
        for(int i = 0; i < size; i++){
            inventory.putIfAbsent(code, new ItemSelf(code));
            code++;
        }
    }

    public void addItemsToInventory(int code, Item item) {
        ItemSelf itemSelf = getSelf(code);
        itemSelf.AddItem(item);
    }

    public List<Item> getItemsByCode(int code) {
        ItemSelf itemSelf = getSelf(code);
        return itemSelf.getItems();
    }

    public void removeItemFromInventory(int code, Item item) {
        ItemSelf itemSelf = getSelf(code);
        itemSelf.removeItem(item);
    }
    public ItemSelf getSelf(int code) {
        if(!inventory.containsKey(code)){
            throw  new InventoryException("no itemSelf Exist with code : "+code);
        }
        return inventory.get(code);
    }
    public Item getItem(int code){
        ItemSelf itemSelf = getSelf(code);
        return itemSelf.getItem();
    }
    public boolean isOutOfStock(){
        boolean result = true;

        for(Map.Entry<Integer, ItemSelf> entry : inventory.entrySet()){
            if(!entry.getValue().isSoldOut){
                return  false;
            }
        }
        return result;
    }
}

/*------------------Exceptions----------------*/
class InventoryException extends RuntimeException{
    public InventoryException(String message){
        super(message);
    }
}

class VendingMachineContextException extends RuntimeException{
    public VendingMachineContextException(String message){
        super(message);
    }
}


/*------------------InventoryManager----------------*/
//class InventoryManager{
//    private  final Inventory inventory;
//    public InventoryManager(Inventory inventory){
//        this.inventory = inventory;
//    }
//}

/*------------------vendingMachineState----------------*/
interface VendingMachineState{
    public String getStateName();
    public VendingMachineState next(VendingMachineContext context);
}
class IdleState  implements VendingMachineState{
    @Override
    public String getStateName() {
        return "IdleState";
    }
    @Override
    public VendingMachineState next(VendingMachineContext context){
        if(context.getInventory().isOutOfStock()){
            return new OutOfStockState();
        }
        else if (!context.coins.isEmpty() ){
            return new HasCoinState();
        }
        return this;
    }
}

class HasCoinState  implements VendingMachineState{
    @Override
    public String getStateName() {
        return "HasCoinState";
    }
    @Override
    public VendingMachineState next(VendingMachineContext context){
        if(context.getInventory().isOutOfStock()){
            return new OutOfStockState();
        }
        else if (context.coins.isEmpty()){
            return new IdleState();
        }
        else if(context.getCurrentState() instanceof HasCoinState){
            return new SelectProductState();
        }
        return this;
    }
}

class SelectProductState  implements VendingMachineState{
    @Override
    public String getStateName() {
        return "SelectProductState";
    }
    @Override
    public VendingMachineState next(VendingMachineContext context){
        if(context.getInventory().isOutOfStock()){
            return new OutOfStockState();
        }
        else if(context.getCoins().isEmpty()){
            return  new IdleState();
        }
        else if (context.getSelectedItemCode()>0){
            return new DespatchState();
        }
        return this;
    }
}

class DespatchState  implements VendingMachineState{
    @Override
    public String getStateName() {
        return "DespatchState";
    }
    @Override
    public VendingMachineState next(VendingMachineContext context){
        return new IdleState();
    }
}

class OutOfStockState  implements VendingMachineState{
    @Override
    public String getStateName() {
        return "OutOfStockState";
    }
    @Override
    public VendingMachineState next(VendingMachineContext context){
        if(!context.getInventory().isOutOfStock()){
            return new IdleState();
        }
        return this;
    }
}

@Getter
@Setter
class VendingMachineContext {
    List<COIN_TYPE> coins;
    Inventory inventory;
    VendingMachineState currentState;
    int selectedItemCode;
    public VendingMachineContext(Inventory inventory){
        currentState = new IdleState();
        coins = new ArrayList<>();
        selectedItemCode = 0;
        this.inventory = inventory;
        System.out.println("Initalized State : "+currentState.getStateName());
    }

    public void advanceNextState(){
        VendingMachineState nextState = currentState.next(this);
        currentState = nextState;
        System.out.println("Advancing State : "+currentState.getStateName());
    }

    public void clickAddCoinsButton(COIN_TYPE coin){
        if(currentState instanceof IdleState || currentState instanceof HasCoinState){
            coins.add(coin);
            advanceNextState();
        }
        else{
            throw  new VendingMachineContextException("can not add coins in state : "+currentState.getStateName());
        }
    }

    public void clickOnSelectProductButton(int code){
        if(currentState instanceof SelectProductState){
            this.selectedItemCode = code;
            Item item = inventory.getItem(code);
            int totalCoin = getTotalCoinAmount();
            if(item ==null){
                System.out.println("Item is outOfStock , pls select otherItem");
                refundAmount(totalCoin);
            }
            else if(totalCoin<item.getPrice()){
                System.out.println("Insufficient coins , please try again");
                this.selectedItemCode = 0;
            }
            else{
                dispenseItem(item);
            }
            advanceNextState();
        }
        else{
            throw  new VendingMachineContextException("can not select item in state : "+currentState.getStateName());
        }
    }


    private void dispenseItem(Item item){
        System.out.println("Dispensing item : "+item.getName());
        inventory.removeItemFromInventory(this.selectedItemCode , item);
        this.selectedItemCode = 0;
        coins.clear();
        advanceNextState();
    }

    private void refundAmount(int amount){
        System.out.println("Refunding amount : "+amount);
        coins.clear();
    }
    private  int getTotalCoinAmount(){
        return coins.stream().mapToInt(COIN_TYPE::getValue).sum();
    }

}