import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ComponentCard from '../components/ComponentCard.vue'

describe('ComponentCard', () => {
  const defaultProps = {
    component: {
      id: 1,
      name: 'i5-14600KF 散片',
      brand: 'Intel',
      priceMin: 1800,
      priceMax: 2000
    },
    selected: false
  }

  it('renders component name and brand', () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    expect(wrapper.element.tagName).toBe('BUTTON')
    expect(wrapper.text()).toContain('i5-14600KF 散片')
    expect(wrapper.text()).toContain('Intel')
  })

  it('renders price range', () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    expect(wrapper.text()).toContain('¥1800~2000')
  })

  it('applies selected style when selected', () => {
    const wrapper = mount(ComponentCard, {
      props: { ...defaultProps, selected: true }
    })

    expect(wrapper.classes()).toContain('selected')
  })

  it('emits select event on click', async () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    await wrapper.trigger('click')

    expect(wrapper.emitted('select')).toBeTruthy()
  })
})
