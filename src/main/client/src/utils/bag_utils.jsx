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

        const [bag, setBag] = useState(initial);

        this.bag = bag;
        this.setBag = setBag;
    }

    updateBag(bag) {
        localStorage.setItem('bag', JSON.stringify(bag));
        this.setBag(bag);
    }

    addItem(itemId, count) {
        console.log("adding")
        let itemIndex = this.bag.findIndex(x => x.itemId === itemId);

        if (itemIndex === -1) {
            this.bag.push({itemId: itemId, count: count});
        } else {
            this.bag[itemIndex].count += count;
        }

        console.log(this.bag);
        this.updateBag(this.bag);
    }

    removeItem(itemId) {
        let itemIndex = this.bag.findIndex(x => x.itemId === itemId);

        if (itemIndex === -1) {
            console.log("Could not remove element, not in array");
            return;
        }

        this.bag.splice(itemIndex, 1);
        this.updateBag(this.bag);
    }
}

export default Bag;