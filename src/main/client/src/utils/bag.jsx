import {useState} from "react";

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

    updateBag(contents) {
        localStorage.setItem('bag', JSON.stringify(contents));
        this.setBag({
            update: this.bag.last + 1,
            contents: contents
        });
    }

    bagCount() {
        let count = 0;
        for (const item of this.bag.contents) {
            count += item.count;
        }

        return count;
    }

    getCount(type, itemId) {
        let item = this.bag.contents.find(x => x.type === type && x.itemId === itemId);

        if (item == null) {
            return 0;
        }

        return item.count;
    }

    list() {
        return this.bag.contents;
    }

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
            this.bag.contents.push({
                itemId: collection.id,
                collectionId: collection.id,
                itemName: collection.name,
                type: collection.type,
                count: itemsOrCount
            });
        }

        this.updateBag(this.bag.contents);
    }

    removeItem(type, itemId) {
        let itemIndex = this.bag.contents.findIndex(x => x.itemType === type && x.itemId === itemId);

        if (itemIndex === -1) {
            console.log("Could not remove element, not in array");
            return;
        }

        this.bag.contents.splice(itemIndex, 1);
        this.updateBag(this.bag.contents);
    }
}

export default Bag;