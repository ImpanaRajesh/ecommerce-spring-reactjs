import React, {Component} from 'react';
import PropTypes from "prop-types";
import {connect} from "react-redux";
import {FontAwesomeIcon} from "@fortawesome/react-fontawesome";
import {faCartPlus, faPaperPlane} from "@fortawesome/free-solid-svg-icons";

import {IMG_URL} from "../../utils/constants/url";
import {fetchProduct} from "../../actions/product-actions";
import {addToCart} from "../../actions/cart-actions";
import {addReviewToProduct} from "../../actions/user-actions";

class Product extends Component {
    state = {
        author: "",
        message: ""
    };

    componentDidMount() {
        this.props.fetchProduct(this.props.match.params.id);
        window.scrollTo(0, 0);
    }

    addToCart = () => {
        if (!localStorage.getItem("isLoggedIn")) {
            this.props.history.push("/login");
        } else {
            this.props.addToCart(this.props.product, this.props.history);
        }
    }

    addReview = (event) => {
        event.preventDefault();
        const bodyFormData = new FormData();
        bodyFormData.append("productId", this.props.match.params.id);
        bodyFormData.append("author", this.state.author);
        bodyFormData.append("message", this.state.message);
        this.props.addReviewToProduct(bodyFormData);
    };

    handleInputChange = (event) => {
        const {name, value} = event.target;
        this.setState({
            [name]: value
        });
    };

    render() {
        const {author, message} = this.state;
        const {product, reviews} = this.props;
        const {authorError, messageError} = this.props.errors;

        return (
            <div className="container mt-5 pb-5">
                <div className="row">
                    <div className="col-md-5">
                        <div>
                            <img src={process.env.PUBLIC_URL + `/images/products/${product.filename}`}
                                alt={product.productTitle} className="rounded mx-auto w-100"/>
                        </div>
                    </div>
                    <div className="col-md-7">
                        <h2>{product.productTitle}</h2>
                        <h3>{product.manufacturer}</h3>
                        <p>Product code: <span>{product.id}</span></p>
                        <p style={{color: "#54C0A1"}}>In Stock</p>
                        <div className="row ml-1">
                            <h6 className="mr-5"><span>${product.price}</span>.00</h6>
                            <button type="submit"
                                    className="btn btn-success mx-3"
                                    onClick={this.addToCart}>
                                <FontAwesomeIcon className="mr-2 fa-lg" icon={faCartPlus}/> ADD TO CART
                            </button>
                        </div>
                        <br/>
                        <table className="table">
                            <tbody>
                                <tr>
                                    <td>Product title:</td>
                                    <td>{product.productTitle}</td>
                                </tr>
                                <tr>
                                    <td>Manufacturer:</td>
                                    <td>{product.manufacturer}</td>
                                </tr>
                                <tr>
                                    <td>Release year:</td>
                                    <td>{product.year}</td>
                                </tr>
                                <tr>
                                    <td>Category:</td>
                                    <td>{product.category}</td>
                                </tr>
                                <tr>
                                    <td>Description:</td>
                                    <td>{product.description}</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div className="mt-5">
                    <h3 className="text-center mb-5">REVIEWS</h3>
                    {reviews.length === 0 ? <p className="text-center">There are no reviews for this product.</p> :
                        reviews.map((review) => {
                            return (
                                <div key={review.id}>
                                    <div className="form row mt-5">
                                        <div className="col-3">
                                            <p><b>{review.author}</b></p>
                                            <p>{review.date}</p>
                                        </div>
                                        <div className="col">
                                            <p>{review.message}</p>
                                        </div>
                                    </div>
                                    <hr/>
                                </div>
                            );
                        })
                    }
                    <form onSubmit={this.addReview}>
                        <div className="form-group border mt-5">
                            <div className="mx-3 my-3">
                                <label><span className="text-danger"><b>*</b></span> Your name</label>
                                <input
                                    type="text"
                                    className={authorError ? "form-control is-invalid" : "form-control"}
                                    name="author"
                                    value={author}
                                    onChange={this.handleInputChange}/>
                                <div className="invalid-feedback">{authorError}</div>
                                <label><span className="text-danger"><b>*</b></span> Message text</label>
                                <textarea
                                    rows="4"
                                    className={messageError ? "form-control is-invalid" : "form-control"}
                                    name="message"
                                    value={message}
                                    style={{resize: "none"}}
                                    onChange={this.handleInputChange}/>
                                <div className="invalid-feedback">{messageError}</div>
                                <button type="submit" className="btn btn-dark mt-3">
                                    <FontAwesomeIcon className="mr-2" icon={faPaperPlane}/>Post a review
                                </button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        );
    }
}

Product.propTypes = {
    fetchProduct: PropTypes.func.isRequired,
    addToCart: PropTypes.func.isRequired,
    product: PropTypes.object.isRequired,
    reviews: PropTypes.array.isRequired,
    errors: PropTypes.object.isRequired,
};

const mapStateToProps = (state) => ({
    product: state.product.product,
    reviews: state.product.reviews,
    errors: state.user.errors
});

const mapDispatchToProps = (dispatch) => {
    return {
        fetchProduct: (id) => dispatch(fetchProduct(id)),
        addToCart: (id, history) => dispatch(addToCart(id, history)),
        addReviewToProduct: (data) => dispatch(addReviewToProduct(data)),
    }
};

export default connect(mapStateToProps, mapDispatchToProps)(Product);
