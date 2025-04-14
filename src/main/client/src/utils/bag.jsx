import {useState} from "react";
import {setAlert} from "../components/Alert.jsx";

/**
 * Represents the bag for the user.
 * Keeps track of all items the user added to their bag.
 *
 * The bag keeps in sync with local storage.
 */
class Bag {
    constructor() {
        let initial;

        try {
            initial = JSON.parse(localStorage.getItem("bag"));
        } catch (_) {
            initial = [];
        }

        if (initial == null) {
            initial = [];
        }

        const [bag, setBag] = useState({update: 0, contents: initial});

        this.bag = bag;
        this.setBag = setBag;
    }

    /**
     * Update the contents of the bag. Will place the new contents in the state and local storage.
     * @param contents The modified bag contents.
     * @private
     */
    _updateBag(contents) {
        localStorage.setItem('bag', JSON.stringify(contents));
        this.setBag({
            update: this.bag.last + 1,
            contents: contents
        });
    }

    /**
     * Get the amount of items currently in the bag.
     * @returns {number} Amount of items in the bag
     */
    bagCount() {
        let count = 0;
        for (const item of this.bag.contents) {
            const number = Number.parseInt(item.count);

            if (!Number.isNaN(number)) {
                count += number;
            }
        }

        return count;
    }

    /**
     * Get the amount of items with the given ID in the bag.
     * @param type The type of the item collection
     * @param itemId The ID of the item (type == 0) / item collection (type == 1 || type == 2)
     * @returns {number} The amount of items
     */
    getCount(type, itemId) {
        let item = this.bag.contents.find(x => x.type === type && x.itemId === itemId);

        if (item == null) {
            return 0;
        }

        return item.count;
    }

    /**
     * Get a list of all the bag contents.
     * @returns {list<{itemId: number, collectionId: number, itemName: string, type: number,count: number}>}
     */
    list() {
        return this.bag.contents;
    }

    /**
     * Add an item by count or items to a bag.
     * For individual items, the `itemsOrCount` param should be a list of item ids that need to be added.
     * For bulk or infinite items, the `itemsOrCount` param should be the amount (count) of items that need to be added.
     * @param collection The collection information of the item {id, name, type}
     * @param itemsOrCount The items or count to be added
     */
    addItems(collection, itemsOrCount) {
        if (collection.type === 0) {
            for (const item of itemsOrCount) {
                this.bag.contents.push({
                    itemId: item.id,
                    collectionId: collection.id,
                    itemName: collection.name,
                    type: collection.type,
                    count: 1
                });
            }
        } else {
            const itemIndex = this.bag.contents.findIndex(x => x.type === collection.type && x.itemId === collection.id);

            if (itemIndex === -1) {
                this.bag.contents.push({
                    itemId: collection.id,
                    collectionId: collection.id,
                    itemName: collection.name,
                    type: collection.type,
                    count: itemsOrCount
                });
            } else {
                this.bag.contents[itemIndex].count += itemsOrCount;
            }
        }

        setAlert("success", "Added item(s) to your bag.");
        this._updateBag(this.bag.contents);
    }

    /**
     * Modify the count of one of the items. Does not support items with type 0!
     * @param type The type of the item (1 (bulk) or 2 (infinite))
     * @param collectionId The id of the item collection you want to modify
     * @param newCount The new count the bag should have for this collection
     */
    setItems(type, collectionId, newCount) {
        if (type === 0) {
            console.error("Cannot change count of individual items!");
            return;
        }

        if (newCount == null || newCount === "") {
            return;
        }

        // Setting to 0 is the same as removing, so do that instead
        if (newCount === 0) {
            this.removeItem(type, collectionId);
            return;
        }

        const itemIndex = this.bag.contents.findIndex(x => x.type === type && x.itemId === collectionId);
        if (itemIndex === -1) {
            return;
        }

        this.bag.contents[itemIndex].count = newCount;
        this._updateBag(this.bag.contents);
    }

    /**
     * Remove an item entirely from the bag.
     * @param type The type of the item
     * @param itemId The item (type == 0) or collection (type == 1 or type == 2) id
     */
    removeItem(type, itemId) {
        let itemIndex = this.bag.contents.findIndex(x => x.type === type && x.itemId === itemId);

        if (itemIndex === -1) {
            console.log("Could not remove element, not in array");
            setAlert("danger", "Something went wrong while trying to change your bag.");
            return;
        }

        setAlert("success", "Removed the item(s) from your bag.");

        this.bag.contents.splice(itemIndex, 1);
        this._updateBag(this.bag.contents);
    }

    /**
     * Remove all items from the bag. Should only be used after checkout.
     */
    clear() {
        this._updateBag({});
    }
}

export default Bag;