package remotedvr.swiftconnection.Type;

public class Size {

	protected int width = 0;
	protected int height = 0;
	
	public Size() {
	}
	
	public Size(int width, int height) {
		
		this.width = width;
		this.height = height;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWidth() {
		
		return width;
	}
	
	public int getHeight() {
		
		return height;
	}
	
}
