package slms.decorator;

public class FeaturedBookDecorator implements BookComponent {

    private final BookComponent inner;

    public FeaturedBookDecorator(BookComponent inner) {
        this.inner = inner;
    }

    @Override
    public String getDescription() {
        return inner.getDescription() + " [FEATURED]";
    }
}
