package game;
import java.util.ArrayList;

import gui.MonsterBattleGUI;

public class Game {
    
    // The window. You call its methods; you never need to open src/gui.
    private MonsterBattleGUI gui;
    
    // Game state: change these, then tell the gui.
    private ArrayList<Monster> monsters;
    private ArrayList<Item> inventory;
    private int playerHealth;
    private boolean shield_up = false;
    private int maxHealth;

    // ACCESSORS
    public MonsterBattleGUI getGUI(){ return gui;}
    public ArrayList<Monster> getMonsters() {return monsters;}
    
    public static void main(String[] args) {
        // main is static, so it makes one Game object to play (Unit 3.7).
        Game game = new Game();
        game.play();
    }
    
    public void play() {
        setupGame();
        gameLoop();
    }
    
    private void setupGame() {
        // Create the GUI
        gui = new MonsterBattleGUI("Off Brand Dungeon Crawler Carl (i unfortuanatly haven't read it)");
        
        // dificulty selection 
        playerHealth = 100;
        gui.setPlayerMaxHealth(playerHealth);
        gui.updatePlayerHealth(playerHealth);
        
        monsters = new ArrayList<>();
        monsters.add(new Monster(this)); 
        monsters.add(new Monster(this, "robotics"));
        monsters.add(new Monster(this, "pfundstein"));
        gui.updateMonsters(monsters);
        
        //INVENTORY
        inventory = new ArrayList<>();
        addOracleCardMoth(0);
        addOracleCardWolf(60);
        addOracleCardBadger(30);
        addOracleCardCoyote(10);
        addPuppy(100);
        gui.updateInventory(inventory);
        
        String[] buttons = {"Attack", "Defend", "Heal", "Use Item"};
        gui.setActionButtons(buttons);
        
        // Welcome message
        gui.displayMessage("Battle Start! Choose your action.");
    }
    
    // Player turn, then monster turn, until one side is gone.
    private void gameLoop() {
        // Keep playing while monsters alive and player alive
        while (countLivingMonsters() > 0 && playerHealth > 0) {
            
            // PLAYER'S TURN
            gui.displayMessage("Your turn! HP: " + playerHealth);
            int action = gui.waitForAction();  // Wait for button click (0-3)
            handlePlayerAction(action);
            gui.updateMonsters(monsters);
            gui.pause(500);
            
            // MONSTER'S TURN (if any alive and player alive)
            if (countLivingMonsters() > 0 && playerHealth > 0) {
                monsterAttack();
                gui.updateMonsters(monsters);
                gui.pause(500);
            }
        }
        
        // Game over!
        if (playerHealth <= 0) {
            gui.displayMessage("💀 DEFEAT! You have been defeated...");
        } else {
            gui.displayMessage("🎉 VICTORY! You defeated all monsters!");
        }
    }
    
    // The four buttons, left to right, are 0 to 3.
    private void handlePlayerAction(int action) {
        switch (action) {
            case 0: // Attack button
                attackMonster();
                break;
            case 1: // Defend button
                defend();
                break;
            case 2: // Heal button
                heal();
                break;
            case 3: // Use Item button
                useItem();
                break;
        }
    }
    
    private void attackMonster() {
       Monster target = getRandomLivingMonster();
       // determine damage
        int damage = (int)(Math.random() * 10 + 20);
       // apply damage
        target.takeDamage(damage);
       // show message
       gui.displayMessage("you hit for " + damage + " points!");
    } 
    

    private void defend() {
        // figure out how to get shield on the gui 
       
         
        gui.displayMessage("SHIELD UP! all damage will be halved");

    }
    
    private void heal() {
        // random number 0-100
        int healNumber =(int)(Math.random() * 100); 
        if(playerHealth > maxHealth){
            maxHealth = playerHealth;
            gui.setPlayerMaxHealth(maxHealth);
        } 
        gui.updatePlayerHealth(playerHealth);
        gui.displayMessage("You healed for " + healNumber + " points");
    }
    
    // Uses the first item in the inventory.
    private void useItem() {
        if (inventory.isEmpty()) {
            gui.displayMessage("No items in inventory!");
            return;
        }
        
        // Use first item
        Item item = inventory.remove(0);
        gui.updateInventory(inventory);
        item.use();  // The item knows what to do!

        
    }

    //puppy attacks all monsters
    private void addPuppy(int damage){
        inventory.add(new Item("Puppy", "🐶", () -> {
            for(Monster m: monsters) {
                if (m.health() > 0){
                    m.takeDamage(damage);
                }
            }
            gui.displayMessage("Woof. All monsters take " + damage + " damage!");
            gui.updateMonsters(monsters);
        }));
    }


    // the moth and eucalyptus 
    private void addOracleCardMoth(int damage){
        inventory.add(new Item("XIII", "🃏", ()->{
            for(Monster m: monsters){
                if(m.health() > 0){
                    m.takeDamage(damage);
                }
            }
        }));
    }


    // the wolf and rose hip
    private void addOracleCardWolf(int heal){
        inventory.add(new Item("XXV", "🃏", ()->{
            playerHealth = Math.min(playerHealth, playerHealth + heal);
            gui.updatePlayerHealth(playerHealth);
            gui.displayMessage("You pulled the wolf and rose hip. They granted you " + heal + " health points!");
        }));
    }


    //the badger and ginkgo 
    private void addOracleCardBadger(int heal){
        inventory.add(new Item("XXXII", "🃏", ()-> {
            playerHealth = Math.min(playerHealth, playerHealth + heal); 
            gui.updatePlayerHealth(playerHealth);
            gui.displayMessage("You pulled the badger and ginkgo. They granted you " + heal + " health points!");

        }));
    }

    // the coyote and datura 
    private void addOracleCardCoyote(int takeDamage){
        inventory.add(new Item("XXXVII", "🃏", () ->{
            if(playerHealth >0){
                playerHealth -= takeDamage; 
            }
            gui.updatePlayerHealth(playerHealth); 
            gui.displayMessage("You pulled the coyote and datura. You take " + takeDamage + " damage points");
        }));
    }

    
   
    private void monsterAttack() {
        Monster monster = getRandomLivingMonster();
          
        double incomingDamage = monster.damage();
        if(shield_up){
            incomingDamage /= 2; 
        }
        playerHealth -= incomingDamage;

        gui.displayMessage("Monster hits for " + monster.damage());
        


        gui.displayMessage("Monster hits for " + monster.damage()); 
        gui.updatePlayerHealth(playerHealth);
    }
    
    // Helpers. Add your own below these two.
    private int countLivingMonsters() {
        int count = 0;
        for (Monster m : monsters) {
            if (m.health() > 0) count++;
        }
        return count;
    }
    
    private Monster getRandomLivingMonster() {
        ArrayList<Monster> alive = new ArrayList<>();
        for (Monster m : monsters) {
            if (m.health() > 0) alive.add(m);
        }
        if (alive.isEmpty()) return null;
        return alive.get((int)(Math.random() * alive.size()));
    }
}