function Inventory() {
    return (
        <div>
            <div className="contents">
                <form>
                    <div className="input-group mb-3">
                        <div className="form-floating">
                            <input type="email" className="form-control" id="searchInput"/>
                            <label htmlFor="searchInput">Search</label>
                        </div>
                        <button className="btn btn-outline-primary" type="button" id="button-addon2">Button</button>
                    </div>
                </form>
            </div>
        </div>
    );
}

export default Inventory;