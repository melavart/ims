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

    getCount(itemId) {
        let item = this.bag.contents.find(x => x.itemId === itemId);

        if (item == null) {
            return 0;
        }

        return item.count;
    }

    list() {
        return this.bag.contents;
    }

    addItems(itemName, items) {
        for (const item of items) {
            let itemIndex = this.bag.contents.findIndex(x => x.itemId === item.itemId);

            if (itemIndex === -1) {
                this.bag.contents.push({itemId: item.itemId, itemName: itemName, count: item.itemCount});
            } else {
                this.bag.contents[itemIndex].count += item.itemCount;
            }
        }

        this.updateBag(this.bag.contents);
    }

    removeItem(itemId) {
        let itemIndex = this.bag.contents.findIndex(x => x.itemId === itemId);

        if (itemIndex === -1) {
            console.log("Could not remove element, not in array");
            return;
        }

        this.bag.contents.splice(itemIndex, 1);
        this.updateBag(this.bag.contents);
    }
}

export default Bag;